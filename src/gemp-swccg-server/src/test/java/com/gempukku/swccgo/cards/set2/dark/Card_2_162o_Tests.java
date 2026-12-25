package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** URoRRuR'R'R's Hunting Rifle */
public class Card_2_162o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("saber", "9_90"); // Luke's Lightsaber
                    put("creature", "4_3"); // Bog-wing
                    put("swamp", "4_87"); // Dagobah Swamp
                }},
                new HashMap<>() {{
                    put("card", "2_162o");
                    put("bast", "1_165"); // Chief Bast
                    put("trooper", "1_194"); // Stormtrooper
                    put("droid", "1_192"); // R1-G4 (Arone-Geefour)
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void URoRRuRRRsHuntingRiflePrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("URoRRuR'R'R's Hunting Rifle", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RIFLE);
        }});
    }

    private int GetForceUsedToDeployOn(String character) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bast"), scn.GetDSCard("trooper"), scn.GetDSCard("droid"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("droid")));
        scn.DSChooseCard(scn.GetDSCard(character));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard(character), scn.GetDSCard("card")));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void URoRRuRRRsHuntingRiflePrintedUsesOneForceToDeployOnChiefBastOrThreeOnOtherNonDroidCharacter() {
        assertEquals(1, GetForceUsedToDeployOn("bast"));
        assertEquals(3, GetForceUsedToDeployOn("trooper"));
    }

    private boolean Hits(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bast"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        scn.AttachCardsTo(scn.GetDSCard("bast"), scn.GetDSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSStartingLocation());
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        return scn.GetLSCard("luke").isHit();
    }

    @Test
    public void URoRRuRRRsHuntingRiflePrintedHitsCharacterIfDestinyMinusOneIsMoreThanAbility() {
        assertTrue(Hits(6)); //5 is more than ability of 4, but not more than defense value of 5
        assertFalse(Hits(5));
    }

    private Zone GetCreatureZoneAfterFiring(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("swamp"));
        scn.MoveCardsToLocation(scn.GetLSCard("swamp"), scn.GetDSCard("bast"), scn.GetLSCard("creature"));
        scn.AttachCardsTo(scn.GetDSCard("bast"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetLSCard("swamp"), "attack");
        scn.PassAllResponses();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("creature"));
        scn.PassAllResponses();
        return scn.GetLSCard("creature").getZone();
    }

    @Test
    public void URoRRuRRRsHuntingRiflePrintedMakesCreatureLostIfDestinyPlusTwoIsMoreThanDefenseValue() {
        assertEquals(Zone.TOP_OF_LOST_PILE, GetCreatureZoneAfterFiring(1));
        assertEquals(Zone.AT_LOCATION, GetCreatureZoneAfterFiring(0));
    }
}
