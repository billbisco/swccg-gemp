package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_7_269_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("casino", "7_269");
                    put("sabacc", "5_134");
                    put("lando", "5_99");
                    put("klaatu", "6_112");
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
    public void CloudCityCasinoStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("casino").getBlueprint();

        assertEquals("Cloud City: Casino", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals("Unless you have a gambler here, you may not use wild cards in Cloud City Sabacc.", card.getLocationLightSideGameText());
        assertEquals("Whenever your gambler present here wins Cloud City Sabacc, retrieve 2 Force (3 if Lando).", card.getLocationDarkSideGameText());
        assertEquals(2, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_LOCATION);
        }});
    }

    private int forceRetrievedByWinner(VirtualTableScenario scn, String gambler, boolean atCasino) {
        var casino = scn.GetDSCard("casino");
        var sabacc = scn.GetDSCard("sabacc");
        var player = scn.GetDSCard(gambler);

        scn.StartGame();
        scn.MoveLocationToTable(casino);
        scn.MoveCardsToLocation(atCasino ? casino : scn.GetLSStartingLocation(), player);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4), scn.GetDSFiller(5));
        scn.MoveCardsToDSHand(sabacc);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(4);
        scn.PrepareDSDestiny(5);
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(1);
        scn.DSPlayCard(sabacc);
        scn.DSChooseCard(player);
        scn.PassAllResponsesUntil("Do you want to draw another sabacc card?");
        scn.LSChooseNo();
        scn.DSChooseNo();
        System.out.println("DBG "+scn.GetCurrentPlayer().charAt(0)+scn.GetCurrentPhase()+" "+scn.DescribeDecision("Dark Side Player")+" / "+scn.DescribeDecision("Light Side Player"));
        if (scn.DSDecisionAvailable("total")) {
            scn.DSChooseNo();
        }
        int lost = scn.GetDSLostPileCount();
        scn.PassAllResponses();
        System.out.println("DBG "+scn.GetCurrentPlayer().charAt(0)+scn.GetCurrentPhase()+" "+scn.DescribeDecision("Dark Side Player")+" / "+scn.DescribeDecision("Light Side Player"));
        return lost - scn.GetDSLostPileCount();
    }

    @Test
    public void CloudCityCasinoRetrievesTwoForceForWinningGamblerThreeForLando() {
        var scn = GetScenario();
        assertEquals(2, forceRetrievedByWinner(scn, "klaatu", true));
        assertEquals(3, forceRetrievedByWinner(GetScenario(), "lando", true));
        assertEquals(0, forceRetrievedByWinner(GetScenario(), "klaatu", false));
    }
}
