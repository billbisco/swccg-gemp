package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_8_066_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("yub", "8_66");
                    put("tribesman", "8_13");
                    put("spearman", "8_12");
                    put("rebel", "1_28");
                    put("bow", "8_87");
                    put("logjam", "8_48");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("deadEwok", "8_139");
                    put("tyranny", "8_147");
                    put("order", "8_123");
                    put("forest", "8_161");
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
    public void YubYubStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("yub").getBlueprint();

        assertEquals("Yub Yub!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private VirtualTableScenario ewoksOnEndor() {
        var scn = GetScenario();
        var forest = scn.GetDSCard("forest");
        scn.MoveCardsToLSHand(scn.GetLSCard("yub"));
        scn.StartGame();
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, scn.GetLSCard("tribesman"), scn.GetLSCard("spearman"), scn.GetLSCard("rebel"));
        return scn;
    }

    @Test
    public void YubYubUsedAddsOneToForfeitOfYourEwoksForRemainderOfTurn() {
        var scn = ewoksOnEndor();
        var tribesman = scn.GetLSCard("tribesman");
        var spearman = scn.GetLSCard("spearman");
        var rebel = scn.GetLSCard("rebel");
        scn.SkipToLSTurn(Phase.CONTROL);
        int tribesmanForfeit = scn.GetForfeit(tribesman);
        int spearmanForfeit = scn.GetForfeit(spearman);
        int rebelForfeit = scn.GetForfeit(rebel);
        scn.LSPlayUsedInterrupt(scn.GetLSCard("yub"));
        scn.PassAllResponses();
        assertEquals(tribesmanForfeit + 1, scn.GetForfeit(tribesman));
        assertEquals(spearmanForfeit + 1, scn.GetForfeit(spearman));
        assertEquals(rebelForfeit, scn.GetForfeit(rebel));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("yub"));

        scn.SkipToDSTurn(Phase.CONTROL);
        assertEquals(tribesmanForfeit, scn.GetForfeit(tribesman));
    }

    @Test
    public void YubYubLostRetrievesOneCardWithEwokInTitle() {
        var scn = ewoksOnEndor();
        var bow = scn.GetLSCard("bow");
        var logjam = scn.GetLSCard("logjam");
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("luke"), bow, logjam);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("yub"), "Retrieve");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount());
        scn.ChooseCardBPFromSelection(scn.LS, bow);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, bow);
        assertInZone(Zone.LOST_PILE, logjam, scn.GetLSCard("luke"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("yub"));
    }

    @Test
    public void YubYubLostCancelsDeadEwok() {
        var scn = ewoksOnEndor();
        var deadEwok = scn.GetDSCard("deadEwok");
        var tribesman = scn.GetLSCard("tribesman");
        scn.MoveCardsToDSHand(deadEwok);
        scn.SkipToPhase(Phase.CONTROL);
        int forfeit = scn.GetForfeit(tribesman);
        scn.DSPlayCard(deadEwok, "forfeit");
        scn.DSChooseCard(tribesman);
        scn.LSPlayLostInterrupt(scn.GetLSCard("yub"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, deadEwok, scn.GetLSCard("yub"));
        assertEquals(forfeit, scn.GetForfeit(tribesman));
    }

    @Test
    public void YubYubLostCancelsImperialTyranny() {
        var scn = ewoksOnEndor();
        var forest = scn.GetDSCard("forest");
        var tyranny = scn.GetDSCard("tyranny");
        scn.MoveCardsToDSHand(tyranny);
        scn.MoveCardsToLocation(forest, scn.GetDSFiller(1));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(forest);
        scn.PassBattleStartResponses();
        scn.DSPlayCard(tyranny);
        scn.LSPlayLostInterrupt(scn.GetLSCard("yub"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, tyranny, scn.GetLSCard("yub"));
        assertEquals(0, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void YubYubLostCancelsEmpiresNewOrderOnTable() {
        var scn = ewoksOnEndor();
        var order = scn.GetDSCard("order");
        scn.MoveCardsToDSSideOfTable(order);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("yub"), "Cancel");
        scn.LSChooseCard(order);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, order, scn.GetLSCard("yub"));
    }
}
