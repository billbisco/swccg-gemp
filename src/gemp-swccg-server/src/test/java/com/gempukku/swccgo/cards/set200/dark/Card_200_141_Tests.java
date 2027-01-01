package com.gempukku.swccgo.cards.set200.dark;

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

/** Blaster Rifle */
public class Card_200_141_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("speeder", "3_69"); // Snowspeeder
                }},
                new HashMap<>() {{
                    put("card", "200_141"); // Blaster Rifle
                    put("trooper", "1_194"); // Stormtrooper
                    put("bast", "1_165"); // Chief Bast
                    put("boba", "7_167"); // Boba Fett
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BlasterRifleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Blaster Rifle", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_0);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER_RIFLE);
        }});
    }

    @Test
    public void BlasterRifleDeploysOnYourImperialWarriorWhichIsPowerPlusOne() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetDSCard("bast"), scn.GetDSCard("boba"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        int power = scn.GetPower(scn.GetDSCard("trooper"));
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("bast")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("boba")));
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("trooper"), scn.GetDSCard("card")));
        assertEquals(power + 1, scn.GetPower(scn.GetDSCard("trooper")));
    }

    private boolean Hits(String target, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetLSCard("luke"), scn.GetLSCard("speeder"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSStartingLocation());
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        assertEquals(scn.GetLSCard(target).isHit(), scn.game().getModifiersQuerying().cannotSatisfyAttrition(scn.gameState(), scn.GetLSCard(target)));
        return scn.GetLSCard(target).isHit();
    }

    @Test
    public void BlasterRifleAddsOneIfTargetingCharacterAndTargetHitMayNotSatisfyAttrition() {
        assertTrue(Hits("luke", 4));
        assertFalse(Hits("luke", 3));
    }

    @Test
    public void BlasterRifleAddsTwoIfTargetingVehicle() {
        assertTrue(Hits("speeder", 3));
        assertFalse(Hits("speeder", 2));
    }
}
