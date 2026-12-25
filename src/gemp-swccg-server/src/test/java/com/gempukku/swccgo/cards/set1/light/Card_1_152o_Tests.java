package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Blaster */
public class Card_1_152o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_152o");
                    put("trooper", "1_28"); // Rebel Trooper
                    put("pilot", "1_27"); // Rebel Pilot
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194"); // Stormtrooper
                    put("pike", "9_179"); // Force Pike
                    put("speeder", "1_310"); // Ubrikkian 9000 Z001
                    put("pilot", "1_180"); // Imperial Pilot
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void BlasterPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Blaster", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
        }});
    }

    @Test
    public void BlasterPrintedDeploysOnWarriorOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetLSCard("pilot"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("pilot")));
        scn.LSChooseCard(scn.GetLSCard("trooper"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("trooper"), scn.GetLSCard("card")));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    private boolean Hits(String target, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard("stormtrooper"), scn.GetDSCard("speeder"));
        scn.BoardAsPilot(scn.GetDSCard("speeder"), scn.GetDSCard("pilot"));
        scn.AttachCardsTo(scn.GetDSCard("stormtrooper"), scn.GetDSCard("pike"));
        scn.AttachCardsTo(scn.GetLSCard("trooper"), scn.GetLSCard("card"));
        scn.LSActivateForceCheat(2);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, scn.GetDSStartingLocation());
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(scn.GetDSCard(target));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        return scn.GetDSCard(target).isHit();
    }

    @Test
    public void BlasterPrintedHitsCharacterIfDestinyIsMoreThanAbility() {
        assertTrue(Hits("stormtrooper", 2)); //not more than defense value of 2
        assertFalse(Hits("stormtrooper", 1));
    }

    @Test
    public void BlasterPrintedHitsVehicleIfDestinyIsMoreThanManeuver() {
        assertTrue(Hits("speeder", 7));
        assertFalse(Hits("speeder", 6));
    }
}
