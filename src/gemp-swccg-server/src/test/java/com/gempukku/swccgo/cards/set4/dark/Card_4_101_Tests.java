package com.gempukku.swccgo.cards.set4.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_4_101_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("bolt", "1_38");
                    put("purchase", "2_41");
                }},
                new HashMap<>() {{
                    put("ig88", "4_101");
                    put("rifle", "1_312");
                    put("cannon", "4_178");
                    put("speeder", "8_169");
                }},
                20,
                20,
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
    public void IG88StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ig88").getBlueprint();

        assertEquals("IG-88", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.DAGOBAH);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
        }});
    }

    @Test
    public void IG88MayAssassinateCharacterHitByIG88() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var rebel = scn.GetLSCard("rebel");
        var ig88 = scn.GetDSCard("ig88");
        var rifle = scn.GetDSCard("rifle");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, ig88, luke, rebel);
        scn.AttachCardsTo(ig88, rifle);
        scn.DSStartBattleAndSkipToWeaponsSegment(lsSite);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(rifle, "Fire");
        scn.DSChooseCard(luke);
        for (int i = 0; i < 30 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(ig88, "Assassinate")); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(ig88, "Assassinate");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, luke);
    }

    @Test
    public void IG88DoesNotAssassinateCharacterWhenDeclined() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var rebel = scn.GetLSCard("rebel");
        var ig88 = scn.GetDSCard("ig88");
        var rifle = scn.GetDSCard("rifle");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, ig88, luke, rebel);
        scn.AttachCardsTo(ig88, rifle);
        scn.DSStartBattleAndSkipToWeaponsSegment(lsSite);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(rifle, "Fire");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(luke.isHit());
        assertAtLocation(lsSite, luke);
    }

    @Test
    public void IG88MayInitiateBattleAndBeBattledWithoutAbility() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var ig88 = scn.GetDSCard("ig88");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        //test1: Dark initiates; test2: Light initiates
        scn.MoveCardsToLocation(lsSite, ig88, rebel);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.DSCanInitiateBattle(lsSite)); //test1
        scn.SkipToLSTurn(Phase.BATTLE);
        assertTrue(scn.LSCanInitiateBattle(lsSite)); //test2
    }

    @Test
    public void IG88MayUseTwoDifferentWeapons() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var rebel = scn.GetLSCard("rebel");
        var ig88 = scn.GetDSCard("ig88");
        var rifle = scn.GetDSCard("rifle");
        var cannon = scn.GetDSCard("cannon");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, ig88, luke, rebel);
        scn.AttachCardsTo(ig88, rifle, cannon);
        scn.EnsureDSForcePile(8);
        scn.DSStartBattleAndSkipToWeaponsSegment(lsSite);
        scn.PrepareDSDestiny(0);
        scn.DSUseCardAction(rifle, "Fire");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(cannon, "Fire"));
        assertFalse(scn.DSCardActionAvailable(rifle, "Fire"));
    }

    @Test
    public void IG88AddsTwoToPowerOfVehiclePiloted() {
        var scn = GetScenario();
        var ig88 = scn.GetDSCard("ig88");
        var speeder = scn.GetDSCard("speeder");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, speeder);
        int power = speeder.getBlueprint().getPower().intValue();
        scn.BoardAsPilot(speeder, ig88);
        assertEquals(power + 2, scn.GetPower(speeder));
    }

    @Test
    public void IG88IsImmuneToRestrainingBolt() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var bolt = scn.GetLSCard("bolt");
        var ig88 = scn.GetDSCard("ig88");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, ig88, rebel);
        scn.MoveCardsToLSHand(bolt);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(bolt));
    }
}
