package io.github.veganismftw.templeehptracker;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;

@ConfigGroup(TempleEhpConfig.GROUP)
public interface TempleEhpConfig extends Config
{
	String GROUP = "templeEhpTracker";
	String GAME_MODE_KEY = "gameMode";
	String CANVAS_PRIMARY_KEY = "canvasPrimaryMetric";
	String CANVAS_SECONDARY_KEY = "canvasSecondaryMeasurement";
	String CANVAS_ICON_KEY = "showCanvasSkillIcon";
	String CANVAS_PROGRESS_KEY = "showCanvasProgressBar";
	String CANVAS_ACTIVE_TIME_KEY = "showCanvasActiveTime";

	@ConfigSection(
		name = "Canvas overlay",
		description = "Configure skill and Total-level EHP overlays on the game canvas",
		position = 6
	)
	String CANVAS_SECTION = "canvasOverlay";

	@ConfigSection(
		name = "Lifetime summary",
		description = "Configure offline lifetime estimates in the sidebar",
		position = 7
	)
	String LIFETIME_SECTION = "lifetimeSummary";

	@ConfigItem(
		keyName = GAME_MODE_KEY,
		name = "Game mode",
		description = "Auto uses the account-type varbit; F2P modes must be selected manually",
		position = 0
	)
	default GameModeSetting gameMode()
	{
		return GameModeSetting.AUTO;
	}

	@ConfigItem(
		keyName = "displayMode",
		name = "Display",
		description = "Choose whether XP statistics are shown alongside EHP",
		position = 1
	)
	default DisplayMode displayMode()
	{
		return DisplayMode.EHP_ONLY;
	}

	@Range(min = 0, max = 60)
	@ConfigItem(
		keyName = "pauseAfterMinutes",
		name = "Pause after",
		description = "Pause after this many minutes without XP; 0 disables automatic pausing",
		position = 2
	)
	default int pauseAfterMinutes()
	{
		return 5;
	}

	@ConfigItem(
		keyName = "pauseOnLogout",
		name = "Pause on logout",
		description = "Do not include time spent logged out; world-hop time remains included",
		position = 3
	)
	default boolean pauseOnLogout()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showInactiveSkills",
		name = "Show inactive skills",
		description = "Show skills with no XP gained in the current session",
		position = 4
	)
	default boolean showInactiveSkills()
	{
		return false;
	}

	@ConfigItem(
		keyName = "showSidebarActiveTime",
		name = "Show skill active time",
		description = "Show Active time below each skill in the sidebar tracker",
		position = 5
	)
	default boolean showSidebarActiveTime()
	{
		return false;
	}

	@ConfigItem(
		keyName = "skillTabCanvasMenu",
		name = "Skill-tab canvas option",
		description = "Adds an EHP canvas option to skills and Total level in the skill tab",
		position = 7,
		section = CANVAS_SECTION
	)
	default boolean skillTabCanvasMenu()
	{
		return true;
	}

	@ConfigItem(
		keyName = CANVAS_PRIMARY_KEY,
		name = "Primary measurement",
		description = "Select the first measurement shown on canvas overlays",
		position = 8,
		section = CANVAS_SECTION
	)
	default CanvasMetric canvasPrimaryMetric()
	{
		return CanvasMetric.EHP_GAINED;
	}

	@ConfigItem(
		keyName = CANVAS_SECONDARY_KEY,
		name = "Secondary measurement",
		description = "Select the second measurement shown on canvas overlays",
		position = 9,
		section = CANVAS_SECTION
	)
	default CanvasSecondaryMetric canvasSecondaryMeasurement()
	{
		return CanvasSecondaryMetric.EHP_PER_HOUR;
	}

	@ConfigItem(
		keyName = CANVAS_ICON_KEY,
		name = "Show skill icon",
		description = "Show the skill or Stats-tab icon on canvas overlays",
		position = 10,
		section = CANVAS_SECTION
	)
	default boolean showCanvasSkillIcon()
	{
		return true;
	}

	@ConfigItem(
		keyName = CANVAS_PROGRESS_KEY,
		name = "Show progress bar",
		description = "Show level progress on canvas overlays",
		position = 11,
		section = CANVAS_SECTION
	)
	default boolean showCanvasProgressBar()
	{
		return true;
	}

	@ConfigItem(
		keyName = CANVAS_ACTIVE_TIME_KEY,
		name = "Show active time",
		description = "Show active time on skill and Total level canvas overlays",
		position = 12,
		section = CANVAS_SECTION
	)
	default boolean showCanvasActiveTime()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showLifetimeSummary",
		name = "Show lifetime summary",
		description = "Show locally calculated estimated EHP, time played, and lifetime efficiency. No data is sent anywhere",
		position = 13,
		section = LIFETIME_SECTION
	)
	default boolean showLifetimeSummary()
	{
		return false;
	}
}
