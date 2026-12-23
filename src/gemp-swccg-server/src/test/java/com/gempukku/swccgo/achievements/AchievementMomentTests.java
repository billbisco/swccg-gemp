package com.gempukku.swccgo.achievements;

import com.gempukku.swccgo.game.state.GameCommunicationChannel;
import com.gempukku.swccgo.game.state.GameEvent;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AchievementMomentTests {
    @Test
    public void catalogNameAndPoints() {
        assertEquals("Got Him!", AchievementCatalog.name("got-him"));
        assertEquals(1, AchievementCatalog.points("got-him"));
        assertEquals("Intensify Forward Firepower", AchievementCatalog.name("intensify-forward-firepower"));
        assertEquals(5, AchievementCatalog.points("intensify-forward-firepower"));
        assertEquals("not-in-the-catalog", AchievementCatalog.name("not-in-the-catalog"));
        assertEquals(0, AchievementCatalog.points("not-in-the-catalog"));
    }

    @Test
    public void metalIsSilverWithoutAnEventAndGoldForANamedTournament() {
        assertEquals("silver", AchievementGrants.metal(null, null));
        assertEquals("gold", AchievementGrants.metal("Worlds", null));
    }

    @Test
    public void onlyTheEarnersChannelGetsTheAchievementEvent() {
        GameCommunicationChannel luke = new GameCommunicationChannel("Luke", 1);
        GameCommunicationChannel vader = new GameCommunicationChannel("Vader", 2);

        luke.achievementEarned("Luke", "got-him", "Got Him!", 1, "silver");
        vader.achievementEarned("Luke", "got-him", "Got Him!", 1, "silver");

        List<GameEvent> lukeEvents = luke.consumeGameEvents();
        assertEquals(1, lukeEvents.size());
        GameEvent event = lukeEvents.get(0);
        assertEquals(GameEvent.Type.ACH, event.getType());
        assertEquals("got-him", event.getAchievementId());
        assertEquals("Got Him!", event.getAchievementName());
        assertEquals(1, event.getPoints().intValue());
        assertEquals("silver", event.getMetal());
        assertTrue(vader.consumeGameEvents().isEmpty());
    }

    @Test
    public void theEventCarriesTheCatalogDescriptionForThePopup() {
        GameCommunicationChannel luke = new GameCommunicationChannel("Luke", 1);
        String description = AchievementCatalog.description("location-location-location");
        assertFalse(description.isEmpty());

        luke.achievementEarned("Luke", "location-location-location", AchievementCatalog.name("location-location-location"),
                description, 1, "silver");

        GameEvent event = luke.consumeGameEvents().get(0);
        assertEquals("Location, Location, Location", event.getAchievementName());
        assertEquals(description, event.getAchievementDescription());
        assertEquals("", AchievementCatalog.description("not-in-the-catalog"));
    }
}
