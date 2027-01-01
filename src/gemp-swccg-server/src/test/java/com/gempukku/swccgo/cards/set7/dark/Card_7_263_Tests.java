package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_263_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("defense", "7_263");
                    put("stormtrooper", "1_194");
                    put("blaster", "1_317");
                    put("resistance", "6_147");
                    put("plans", "7_240");
                    put("notry", "4_134");
                    put("iao", "8_126");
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
    public void SurfaceDefenseStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("defense").getBlueprint();

        assertEquals("Surface Defense", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void SurfaceDefenseUsedAddsOneToYourJustDrawnWeaponDestiny() {
        var scn = GetScenario();
        //test1: 4 + 1 is more than Luke's ability of 4
        var luke = scn.GetLSCard("luke");
        var defense = scn.GetDSCard("defense");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var blaster = scn.GetDSCard("blaster");

        scn.StartGame();
        scn.DSExpectDecision("starting interrupt");
        scn.DSPass();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), stormtrooper, luke);
        scn.AttachCardsTo(stormtrooper, blaster);
        scn.MoveCardsToDSHand(defense);
        scn.DSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(4);
        scn.DSUseCardAction(blaster, "Fire");
        scn.DSChooseCard(luke);
        scn.PassResponses("Use ");
        scn.PassResponses("Fire ");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.LSPass();
        scn.DSPlayUsedInterrupt(defense);
        scn.PassAllResponses();
        assertTrue(luke.isHit()); //test1
        assertTrue(scn.GetDSUsedPile().contains(defense));
    }

    @Test
    public void SurfaceDefenseStartingDeploysResistanceSecretPlansAndThereIsNoTry() {
        var scn = GetScenario();
        //test1: those three only
        //test2: the Interrupt is placed in Reserve Deck
        var defense = scn.GetDSCard("defense");
        var resistance = scn.GetDSCard("resistance");
        var plans = scn.GetDSCard("plans");
        var notry = scn.GetDSCard("notry");
        var iao = scn.GetDSCard("iao");

        scn.StartGame();
        scn.MoveCardsToBottomOfDSReserveDeck(resistance, plans, notry, iao);
        scn.DSChooseCard(defense);
        scn.PassAllResponses();
        assertEquals(3, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(resistance);
        scn.PassAllResponses();
        scn.DSChooseCard(plans);
        scn.PassAllResponses();
        scn.DSChooseCard(notry);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, resistance);
        assertInZone(Zone.SIDE_OF_TABLE, plans);
        assertInZone(Zone.SIDE_OF_TABLE, notry);
        assertTrue(scn.GetDSReserveDeck().contains(defense)); //test2
    }
}
