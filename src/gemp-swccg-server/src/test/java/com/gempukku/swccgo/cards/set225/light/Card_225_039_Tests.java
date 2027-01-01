package com.gempukku.swccgo.cards.set225.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Chewie With Blaster Rifle */
public class Card_225_039_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "225_39"); // Chewie With Blaster Rifle
                    put("red3", "1_145"); // Red 3
                    put("tatooine", "1_127"); // Tatooine
                    put("ridge", "3_62"); // North Ridge
                    put("droid", "1_24"); // R2-X2 (Artoo-Extoo)
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("wampa", "3_93"); // Wampa
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ChewieWithBlasterRifleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Chewie With Blaster Rifle", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.PILOT);
            add(Icon.PREMIUM);
            add(Icon.REBEL);
            add(Icon.VIRTUAL_SET_25);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
        assertEquals(Species.WOOKIEE, card.getSpecies());
    }

    @Test
    public void ChewieWithBlasterRifleAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("red3"));
        scn.BoardAsPilot(scn.GetLSCard("red3"), scn.GetLSCard("card"));
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("red3")));
    }

    private int GetBattleDestinyCount(boolean withDroid) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("trooper"));
        if (withDroid)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("droid"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, scn.GetDSStartingLocation());
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void ChewieWithBlasterRifleAddsOneBattleDestinyWhileWithDroid() {
        int count = GetBattleDestinyCount(false);
        assertEquals(count + 1, GetBattleDestinyCount(true));
    }

    private VirtualTableScenario GetFired(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("trooper"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, scn.GetDSStartingLocation());
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void ChewieWithBlasterRifleHitsCharacterWhichIsForfeitZeroIfDestinyPlusOneIsMoreThanDefenseValue() {
        var scn = GetFired(1);
        assertTrue(scn.GetDSCard("trooper").isHit());
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("trooper")));
        scn = GetFired(0);
        assertFalse(scn.GetDSCard("trooper").isHit());
    }

    @Test
    public void ChewieWithBlasterRiflePermanentWeaponMayNotTargetCreature() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("ridge"));
        scn.MoveCardsToLocation(scn.GetLSCard("ridge"), scn.GetLSCard("card"), scn.GetDSCard("wampa"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(scn.GetLSCard("ridge"), "attack");
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Fire"));
    }
}
