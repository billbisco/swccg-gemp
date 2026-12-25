package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_601_075_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                    put("call", "601_75");
                    put("tarkin", "1_179");
                    put("trooper", "1_194");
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
    public void CloseCallVirtualBlockStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("call").getBlueprint();

        assertEquals("Close Call", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertTrue(card.isLegacy());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DAGOBAH);
            add(Icon.LEGACY_BLOCK_2);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario DrawBattleDestiny(boolean darkSide) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("obi"), scn.GetDSCard("tarkin"), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("call"));
        if (darkSide)
            scn.SkipToPhase(Phase.BATTLE);
        else
            scn.SkipToLSTurn(Phase.BATTLE);
        scn.InitiateBattle(darkSide ? scn.DS : scn.LS, site);
        scn.PassForceUseResponses();
        scn.PassBattleStartResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.PrepareDSDestiny(4);
        scn.PrepareDSDestiny(1);
        scn.PrepareLSDestiny(5);
        scn.PlayerChooseYes(darkSide ? scn.DS : scn.LS);
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        if (darkSide)
            scn.LSPass();
        return scn;
    }

    @Test
    public void CloseCallVirtualBlockUsedCancelsAndRedrawsAJustDrawnDestinyDuringBattle() {
        var scn = DrawBattleDestiny(true);
        scn.DSPlayUsedInterrupt(scn.GetDSCard("call"));
        scn.PassAllResponses();
        assertEquals(4, scn.GetDSTotalDestiny());
        assertInZone(Zone.USED_PILE, scn.GetDSCard("call"));
    }

    @Test
    public void CloseCallVirtualBlockLostSubtractsThreeFromAJustDrawnBattleDestiny() {
        var scn = DrawBattleDestiny(false);
        scn.DSPlayLostInterrupt(scn.GetDSCard("call"));
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSTotalDestiny());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("call"));
    }
}
