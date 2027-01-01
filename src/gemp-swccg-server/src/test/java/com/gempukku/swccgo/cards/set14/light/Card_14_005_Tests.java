package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Boss Nass */
public class Card_14_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("entrance", "14_50"); // Naboo: Otoh Gunga Entrance
                    put("swamp", "12_80"); // Naboo: Swamp
                    put("jarjar", "11_4"); // Jar Jar Binks
                    put("luke", "1_19"); // Luke Skywalker
                    put("steady", "14_36"); // Steady, Steady
                    put("trooper", "1_28"); // Rebel Trooper
                    put("card", "14_5"); // Boss Nass
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void BossNassStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Boss Nass", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(Species.GUNGAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.EPISODE_I);
            add(Icon.THEED_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }
    private VirtualTableScenario AtUnderwaterSite(boolean lukeOnNaboo) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("swamp"));
        scn.MoveLocationToTable(scn.GetLSCard("entrance"));
        scn.MoveCardsToLocation(scn.GetLSCard("entrance"), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("swamp"), scn.GetLSCard("jarjar"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(lukeOnNaboo ? scn.GetLSCard("entrance") : scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        return scn;
    }
    @Test
    public void BossNassAddsBattleDestinyInBattleAtAnotherNabooSite() {
        var scn = AtUnderwaterSite(false);
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetLSCard("swamp"));
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }
    @Test
    public void BossNassAddsNoBattleDestinyWhileYouHaveNonGunganOnNaboo() {
        var scn = AtUnderwaterSite(true);
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetLSCard("swamp"));
        assertEquals(0, scn.GetLSBattleDestinyCount());
    }
    @Test
    public void BossNassAddsNoBattleDestinyAwayFromUnderwaterSite() {
        var scn = AtUnderwaterSite(false);
        scn.MoveCardsToLocation(scn.GetLSCard("swamp"), scn.GetLSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetLSCard("swamp"));
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        assertEquals(scn.GetLSAbilityAtLocation(scn.GetLSCard("swamp")) >= 4 ? 1 : 0, scn.GetLSBattleDestinyCount());
    }
    @Test
    public void BossNassAddsNoBattleDestinyOffNaboo() {
        var scn = AtUnderwaterSite(false);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("jarjar"), scn.GetDSCard("vader"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(0, scn.GetLSBattleDestinyCount());
    }
    @Test
    public void BossNassDeploysGunganOrSteadySteadyFromReserveDeckOncePerDeployPhase() {
        var scn = AtUnderwaterSite(false);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("jarjar"), scn.GetLSCard("steady"), scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("jarjar"), scn.GetLSCard("steady"), scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Deploy");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("steady"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("steady"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Deploy"));
    }
    @Test
    public void BossNassMayNotDeployFromReserveDeckWithNonGunganOnNaboo() {
        var scn = AtUnderwaterSite(true);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
