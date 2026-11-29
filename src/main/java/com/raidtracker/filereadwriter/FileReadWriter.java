package com.raidtracker.filereadwriter;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.google.inject.Inject;
import com.raidtracker.RaidTracker;
import com.raidtracker.RaidTrackerItem;
import com.raidtracker.RaidType;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static net.runelite.client.RuneLite.RUNELITE_DIR;
import net.runelite.client.util.Text;

@Slf4j
public class FileReadWriter {

	@Getter
	private String username;
	private String coxDir;
	private String tobDir;
	private String toaDir;
	private String tfaDir;
    private String defaultDir;

	// Log I/O happens on both the Swing thread (panel) and the client thread (plugin);
	// the public read/write methods are synchronized so they take turns.

	// lines of each log that couldn't be parsed; written back unchanged whenever the log is rewritten
	private final Map<String, List<String>> unparsedLines = new ConcurrentHashMap<>();

	@Inject
    @Setter
	private Gson gson;

    public synchronized void writeToFile(RaidTracker raidTracker) {
        String fileName;
		if (raidTracker.isInTheatreOfBlood()) {
            fileName = getRaidFileName(RaidType.TOB);
		} else if (raidTracker.isInTombsOfAmascut()) {
            fileName = getRaidFileName(RaidType.TOA);
		} else if (raidTracker.isInRaidChambers()) {
            fileName = getRaidFileName(RaidType.COX);
		} else if (raidTracker.isInFracturedArchive()) {
            fileName = getRaidFileName(RaidType.TFA);
		} else {
            fileName = getRaidFileName(null);
			log.warn("writeToFile called without an inRaid flag set.", new IllegalStateException());
		}

        try {
			log.debug("writer started");
			//use json format so serializing and deserializing is easy
			JsonParser parser = new JsonParser();
			FileWriter fw = new FileWriter(fileName,true); //the true will append the new data
			gson.toJson(parser.parse(getJSONString(raidTracker, gson, parser)), fw);
			fw.append("\n");
			fw.close();
        } catch (IOException ioe) {
			log.error("IOException: {} in writeToFile", ioe.getMessage());
		}
	}

    public String getJSONString(RaidTracker raidTracker, Gson gson, JsonParser parser) {
		JsonObject RTJson =  parser.parse(gson.toJson(raidTracker)).getAsJsonObject();

		List<RaidTrackerItem> lootList = raidTracker.getLootList();

		//------------------ temporary fix until I can get gson.tojson to work for arraylist<RaidTrackerItem> ---------
		JsonArray lootListToString = new JsonArray();

		for (RaidTrackerItem item : lootList) {
			lootListToString.add(parser.parse(gson.toJson(item, new TypeToken<RaidTrackerItem>() {
			}.getType())));
		}

		RTJson.addProperty("lootList", lootListToString.toString());

		//-------------------------------------------------------------------------------------------------------------

		//massive bodge, works for now
        return RTJson.toString().replace("\\\"", "\"").replace("\"[", "[").replace("]\"", "]");
	}

    public synchronized ArrayList<RaidTracker> readFromFile(String alternateFile, RaidType raidType) {
        String fileName = getRaidFileName(raidType);
        boolean overwriteRTLog = false;
		boolean isOwnLog = alternateFile.length() == 0;

		if (!isOwnLog) {
			fileName = alternateFile;
		}

		ArrayList<RaidTracker> RTList = new ArrayList<>();
		List<String> badLines = new ArrayList<>();

		try (BufferedReader bufferedreader = new BufferedReader(new FileReader(fileName))) {
			JsonParser parser = new JsonParser();
			String line;

			while ((line = bufferedreader.readLine()) != null) {
				if (line.trim().isEmpty()) {
					// a blank line used to end the read (and a later rewrite would then drop everything after it)
					continue;
				}

                if (line.contains("\uFFFD")) {
                    log.info("Found replacement unicode character while reading {} log: attempting to overwrite", Text.titleCase(raidType));
                    line = line.replace("\uFFFD", " ");
                    overwriteRTLog = true;
                }

                if (line.contains("\"challengeMode\":true") || line.contains("\"challengeMode\":false")) {
                    log.info("Found challengeMode set to boolean while reading {} log: attempting to migrate", Text.titleCase(raidType));

                    if (line.contains("\"inTombsOfAmascut\":true") || line.contains("\"inTheatreOfBlood\":true")) {
                        line = line.replace("\"challengeMode\":false", "\"challengeMode\":\"\"");
                    } else {
                        line = line.replace("\"challengeMode\":true", "\"challengeMode\":\"Challenge\"");
                        line = line.replace("\"challengeMode\":false", "\"challengeMode\":\"Normal\"");
                    }

                    overwriteRTLog = true;
                }

				try {
					RaidTracker parsed = gson.fromJson(parser.parse(line), RaidTracker.class);
					if (parsed == null) {
						badLines.add(line);
						continue;
					}
					// hand-edited logs (e.g. "challengeMode": true) slip past the text migration above
					overwriteRTLog |= normalizeChallengeMode(parsed);
					RTList.add(parsed);
				} catch (JsonParseException | IllegalStateException e) {
					log.warn("Bad line: {}", line);
					badLines.add(line);
				}
			}
		} catch (IOException e) {
			log.error("Error occurred reading from file", e);
			return new ArrayList<>();
		}

		if (isOwnLog) {
			unparsedLines.put(fileName, badLines);

			if (overwriteRTLog) {
				backupOnce(fileName, ".pre-1.7.bak");
				updateRTList(RTList, raidType);
			}
		}

		return RTList;
	}

	/**
	 * challengeMode used to be a boolean. Gson reads a JSON boolean into a String field as "true"/"false".
	 *
	 * @return true if the value was changed
	 */
	static boolean normalizeChallengeMode(RaidTracker rt) {
		String mode = rt.getChallengeMode();
		if (mode == null) {
			rt.setChallengeMode("");
			return true;
		}
		if (mode.equalsIgnoreCase("true")) {
			rt.setChallengeMode("Challenge");
			return true;
		}
		if (mode.equalsIgnoreCase("false")) {
			rt.setChallengeMode(rt.isInTheatreOfBlood() || rt.isInTombsOfAmascut() ? "" : "Normal");
			return true;
		}
		return false;
	}

	private static void backupOnce(String fileName, String suffix) {
		Path source = new File(fileName).toPath();
		Path backup = new File(fileName + suffix).toPath();
		if (Files.exists(backup) || !Files.exists(source)) {
			return;
		}
		try {
			Files.copy(source, backup);
			log.info("Backed up {} to {}", source, backup);
		} catch (IOException e) {
			log.warn("Could not back up {}", source, e);
		}
	}

	/**
	 * Rewrites a log: the raid entries, then any lines that couldn't be parsed when it was last read.
	 * Written to a temporary file first and then moved over the log, so a failure never leaves a partial file.
	 */
	private void rewriteLog(String fileName, List<RaidTracker> RTList) throws IOException {
		JsonParser parser = new JsonParser();
		File target = new File(fileName);
		File temp = File.createTempFile("raid_tracker_data", ".tmp", target.getParentFile());

		try {
			try (FileWriter fw = new FileWriter(temp, false)) {
				for (RaidTracker RT : RTList) {
					gson.toJson(parser.parse(getJSONString(RT, gson, parser)), fw);
					fw.append("\n");
				}
				for (String line : unparsedLines.getOrDefault(fileName, Collections.emptyList())) {
					fw.append(line).append("\n");
				}
			}

			try {
				Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (IOException e) {
				Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
			}
		} finally {
			// only still there if something failed; the original log is untouched in that case
			Files.deleteIfExists(temp.toPath());
		}
	}

	public ArrayList<RaidTracker> readFromFile() {
		return readFromFile("", RaidType.COX);
	}

	public ArrayList<RaidTracker> readFromFile(RaidType raidType) {
		return readFromFile("", raidType);
	}

    public synchronized void createFolders() {
		File dir = new File(RUNELITE_DIR, "raid-data tracker");
		IGNORE_RESULT(dir.mkdir());
		dir = new File(dir, username);
		IGNORE_RESULT(dir.mkdir());
		File dir_cox = new File(dir, "cox");
		File dir_tob = new File(dir, "tob");
		File dir_toa = new File(dir, "toa");
		File dir_tfa = new File(dir, "tfa");
        File dir_default = new File(dir, "unknown");
		IGNORE_RESULT(dir_cox.mkdir());
		IGNORE_RESULT(dir_tob.mkdir());
		IGNORE_RESULT(dir_toa.mkdir());
		IGNORE_RESULT(dir_tfa.mkdir());
        IGNORE_RESULT(dir_default.mkdir());
		this.coxDir = dir_cox.getAbsolutePath();
		this.tobDir = dir_tob.getAbsolutePath();
		this.toaDir = dir_toa.getAbsolutePath();
		this.tfaDir = dir_tfa.getAbsolutePath();
        this.defaultDir = dir_default.getAbsolutePath();

		try {
            IGNORE_RESULT(new File(getRaidFileName(RaidType.COX)).createNewFile());
            IGNORE_RESULT(new File(getRaidFileName(RaidType.TOB)).createNewFile());
            IGNORE_RESULT(new File(getRaidFileName(RaidType.TOA)).createNewFile());
            IGNORE_RESULT(new File(getRaidFileName(RaidType.TFA)).createNewFile());
            IGNORE_RESULT(new File(getRaidFileName(null)).createNewFile());
		} catch (IOException e) {
			log.error("Error occurred creating new files", e);
		}
	}

	public synchronized void updateUsername(final String username) {
		this.username = username;
		createFolders();
	}

	// Used for making sure ToA loot and points is accurate
	// Initial write made on reward chest interface opened,
	// this updates after player leaves to account for purples/pets others receive
	public synchronized void updateRTLog(RaidTracker raidTracker, RaidType raidType) {
		try {
            String fileName = getRaidFileName(raidType);
			ArrayList<RaidTracker> RTList = readFromFile(raidType);

			for (int i = 0; i < RTList.size(); i++) {
				RaidTracker RT = RTList.get(i);
				if (RT.getUniqueID().equals(raidTracker.getUniqueID()) && !RT.equals(raidTracker)) {
					log.debug("writer updated log");
					RTList.set(i, raidTracker);
				}
			}

			rewriteLog(fileName, RTList);
		} catch (IOException e) {
			log.error("Error occurred updating the log", e);
		}
	}

	public synchronized void updateRTList(ArrayList<RaidTracker> RTList, RaidType raidType) {
		try {
            String fileName = getRaidFileName(raidType);

			for (RaidTracker RT : RTList) {
				if (RT.getLootSplitPaid() > 0) {
					RT.setSpecialLootInOwnName(true);
                } else {
					// bit of a wonky check, so try to avoid with lootsplitpaid if possible
                    RT.setSpecialLootInOwnName(!RT.getLootList().isEmpty()
                            && RT.getLootList().get(0).getName().equalsIgnoreCase(RT.getSpecialLoot()));
				}
			}

			rewriteLog(fileName, RTList);
		} catch (IOException e) {
			log.error("Error occurred updating the log list", e);
		}
	}

    public synchronized RaidTracker getUnclaimedRewardsRT(long accountHash, RaidType raidType) {
        ArrayList<RaidTracker> logs = readFromFile(raidType);

        logs = logs.stream().filter(
            RT -> RT.getAccountHash() == accountHash
        ).collect(Collectors.toCollection(ArrayList::new));

        if (logs.isEmpty()) return null;

        RaidTracker lastLog = logs.get(logs.size() - 1);

        return lastLog.isChestOpened() ? null : lastLog;
    }

	public synchronized boolean delete(RaidType raidType) {
        File newFile = new File(getRaidFileName(raidType));

		boolean isDeleted = newFile.delete();

		try {
			IGNORE_RESULT(newFile.createNewFile());
		} catch (IOException e) {
			log.error("Error occurred creating new file", e);
		}

		return isDeleted;
	}

    public void IGNORE_RESULT(boolean b) {
    }

    public String getRaidFileName(RaidType raidType) {
        final String DATA_FILE_NAME = "/raid_tracker_data.log";

        if (raidType == null) {
            return defaultDir + DATA_FILE_NAME;
        }

		switch(raidType) {
            case COX:
                return coxDir + DATA_FILE_NAME;
			case TOB:
                return tobDir + DATA_FILE_NAME;
			case TOA:
                return toaDir + DATA_FILE_NAME;
			case TFA:
                return tfaDir + DATA_FILE_NAME;
            default:
                return defaultDir + DATA_FILE_NAME;
		}
	}
}
