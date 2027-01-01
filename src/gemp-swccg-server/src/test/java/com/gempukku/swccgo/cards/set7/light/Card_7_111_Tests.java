package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_111_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("casino", "7_111");
                    put("sabacc", "5_39");
                    put("smuggler", "2_6");
                    put("gambler", "1_9");
                    put("lando", "5_5");
                    put("four", "1_71");
                    put("five", "2_53");
                }},
                new HashMap<>() {{
                    put("dslando", "5_99");
                    put("watto", "11_65");
                    put("one", "1_194");
                    put("two", "1_196");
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
        var card = scn.GetLSCard("casino").getBlueprint();

        assertEquals("Cloud City: Casino", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_LOCATION);
        }});
    }

    @Test
    public void CloudCityCasinoForceIconsAreCorrect() {
        var scn = GetScenario();
        var casino = scn.GetLSCard("casino");

        scn.StartGame();
        scn.MoveLocationToTable(casino);
        assertEquals(2, scn.GetLSIconsOnLocation(casino));
        assertEquals(1, scn.GetDSIconsOnLocation(casino));
    }

    /** Light Side plays Cloud City Sabacc with the given character. */
    private void PlaySabacc(VirtualTableScenario scn, PhysicalCardImpl player, PhysicalCardImpl site, PhysicalCardImpl opponentsCard) {
        var casino = scn.GetLSCard("casino");
        var sabacc = scn.GetLSCard("sabacc");
        var four = scn.GetLSCard("four");
        var five = scn.GetLSCard("five");
        var two = scn.GetDSCard("two");
        scn.MoveLocationToTable(casino);
        scn.MoveCardsToLocation(site, player);
        scn.MoveCardsToLSHand(sabacc);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(6));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(four, five);
        scn.MoveCardsToTopOfDSReserveDeck(opponentsCard, two);
        scn.LSPlayCard(sabacc);
        scn.LSChooseCard(player);
        scn.PassAllResponses();
    }

    private void DeclineMoreCards(VirtualTableScenario scn) {
        var sabacc = scn.GetLSCard("sabacc");
        scn.DSExpectDecision("Do you want to draw another sabacc card?");
        scn.DSChooseNo();
        scn.LSExpectDecision("Do you want to draw another sabacc card?");
        scn.LSChooseNo();
    }

    /** Force retrieved when Light Side wins with the character at the site. */
    private int Retrieved(VirtualTableScenario scn, String character, boolean atCasino) {
        var casino = scn.GetLSCard("casino");
        var one = scn.GetDSCard("one");
        scn.StartGame();
        PlaySabacc(scn, scn.GetLSCard(character), atCasino ? casino : scn.GetLSStartingLocation(), one);
        DeclineMoreCards(scn);
        scn.PassAllResponses();
        return 6 - scn.GetLSLostPileCount();
    }

    @Test
    public void CloudCityCasinoRetrievesTwoForceWhenYourGamblerPresentWinsCloudCitySabacc() {
        var scn = GetScenario();
        assertEquals(2, Retrieved(scn, "gambler", true));
    }

    @Test
    public void CloudCityCasinoRetrievesThreeForceWhenLandoPresentWinsCloudCitySabacc() {
        var scn = GetScenario();
        assertEquals(3, Retrieved(scn, "lando", true));
    }

    @Test
    public void CloudCityCasinoRetrievesNothingWhenGamblerAtAnotherSiteOrNonGamblerWinsCloudCitySabacc() {
        var scn = GetScenario();
        var smuggler = scn.GetLSCard("smuggler");
        var gambler = scn.GetLSCard("gambler");
        //test1: a gambler at the Chasm Walkway
        //test2: a smuggler at the Casino
        assertEquals(0, Retrieved(scn, "gambler", false)); //test1
        assertEquals(0, Retrieved(GetScenario(), "smuggler", true)); //test2
    }

    @Test
    public void CloudCityCasinoDarkSideMayNotUseWildCardsWithoutGamblerHere() {
        var scn = GetScenario();
        var smuggler = scn.GetLSCard("smuggler");
        var dslando = scn.GetDSCard("dslando");
        //test1: Lando (destiny 1) counts as his destiny number
        scn.StartGame();
        PlaySabacc(scn, smuggler, scn.GetLSStartingLocation(), dslando);
        DeclineMoreCards(scn);
        assertEquals(1 + 2, scn.GetDSSabaccTotal()); //test1
    }

    @Test
    public void CloudCityCasinoDarkSideMayUseWildCardsWithGamblerHere() {
        var scn = GetScenario();
        var casino = scn.GetLSCard("casino");
        var smuggler = scn.GetLSCard("smuggler");
        var dslando = scn.GetDSCard("dslando");
        var watto = scn.GetDSCard("watto");

        scn.StartGame();
        scn.MoveLocationToTable(casino);
        scn.MoveCardsToLocation(casino, watto);
        PlaySabacc(scn, smuggler, scn.GetLSStartingLocation(), dslando);
        scn.DSChooseCard(watto);
        scn.PassAllResponses();
        DeclineMoreCards(scn);
        scn.DSChooseCard(dslando);
        scn.DSExpectDecision("Choose wild card value");
    }
}
