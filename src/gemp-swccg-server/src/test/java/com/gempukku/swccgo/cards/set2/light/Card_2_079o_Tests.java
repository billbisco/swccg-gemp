package com.gempukku.swccgo.cards.set2.light;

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

/** Luke's Hunting Rifle */
public class Card_2_079o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "2_79o");
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                    put("droid", "1_24"); // R2-X2 (Artoo-Extoo)
                    put("swamp", "4_87"); // Dagobah Swamp
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194"); // Stormtrooper
                    put("pike", "9_179"); // Force Pike
                    put("creature", "4_108"); // Bog-wing
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void LukesHuntingRiflePrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Luke's Hunting Rifle", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("trooper"), scn.GetLSCard("droid"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("droid")));
        scn.LSChooseCard(scn.GetLSCard(character));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard(character), scn.GetLSCard("card")));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void LukesHuntingRiflePrintedUsesOneForceToDeployOnLukeOrThreeOnOtherNonDroidCharacter() {
        assertEquals(1, GetForceUsedToDeployOn("luke"));
        assertEquals(3, GetForceUsedToDeployOn("trooper"));
    }

    private boolean Hits(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("stormtrooper"));
        scn.AttachCardsTo(scn.GetDSCard("stormtrooper"), scn.GetDSCard("pike"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, scn.GetDSStartingLocation());
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("stormtrooper"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        return scn.GetDSCard("stormtrooper").isHit();
    }

    @Test
    public void LukesHuntingRiflePrintedHitsCharacterIfDestinyMinusOneIsMoreThanAbility() {
        assertTrue(Hits(3)); //2 is more than ability of 1, but not more than defense value of 2
        assertFalse(Hits(2));
    }

    private Zone GetCreatureZoneAfterFiring(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("swamp"));
        scn.MoveCardsToLocation(scn.GetLSCard("swamp"), scn.GetLSCard("luke"), scn.GetDSCard("creature"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(scn.GetLSCard("swamp"), "attack");
        scn.PassAllResponses();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("creature"));
        scn.PassAllResponses();
        return scn.GetDSCard("creature").getZone();
    }

    @Test
    public void LukesHuntingRiflePrintedMakesCreatureLostIfDestinyPlusTwoIsMoreThanDefenseValue() {
        assertEquals(Zone.TOP_OF_LOST_PILE, GetCreatureZoneAfterFiring(1));
        assertEquals(Zone.AT_LOCATION, GetCreatureZoneAfterFiring(0));
    }
}
