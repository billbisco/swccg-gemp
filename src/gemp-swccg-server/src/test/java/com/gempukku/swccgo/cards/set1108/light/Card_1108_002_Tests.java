package com.gempukku.swccgo.cards.set1108.light;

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
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1108_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("aved", "1108_2");
                    put("kalit", "6_22");
                    put("crawler", "1_150");
                    put("jawa", "1_12");
                    put("luke", "1_19");
                    put("camp", "1_131");
                    put("doallyn", "6_38");
                    put("thedit", "7_45");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("dsJawa", "1_183");
                }},
                10, 10,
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
    public void AvedLuunStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("aved").getBlueprint();
        assertEquals("Aved Luun", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void AvedLuunDeploysOnlyOnTatooine() {
        var scn = GetScenario();
        var aved = scn.GetLSCard("aved");
        scn.StartGame();
        scn.MoveCardsToLSHand(aved);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(aved);
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), aved);
    }

    private int DestinyDraws(boolean kalitHere) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("aved"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(kalitHere ? site : scn.GetLSStartingLocation(), scn.GetLSCard("kalit"));
        scn.MoveCardsToLocation(kalitHere ? scn.GetLSStartingLocation() : site, scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void AvedLuunAddsOneBattleDestinyOnlyWithKalit() {
        // total ability is at least 4 in both battles, which draws one
        assertEquals(2, DestinyDraws(true));
        assertEquals(1, DestinyDraws(false));
    }

    @Test
    public void AvedLuunMakesYourJawasAndSandcrawlersDestinyPlusTwo() {
        var scn = GetScenario();
        scn.StartGame();
        var yours = List.of(scn.GetLSCard("jawa"), scn.GetLSCard("crawler"));
        scn.MoveCardsToLSHand(scn.GetLSCard("jawa"), scn.GetLSCard("crawler"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("dsJawa"));
        int[] before = yours.stream().mapToInt(scn::GetDestiny).toArray();
        int luke = scn.GetDestiny(scn.GetLSCard("luke"));
        int dsJawa = scn.GetDestiny(scn.GetDSCard("dsJawa"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("aved"));
        assertEquals(before[0] + 2, scn.GetDestiny(scn.GetLSCard("jawa")));
        assertEquals(before[1] + 2, scn.GetDestiny(scn.GetLSCard("crawler")));
        assertEquals(luke, scn.GetDestiny(scn.GetLSCard("luke")));
        assertEquals(dsJawa, scn.GetDestiny(scn.GetDSCard("dsJawa")));
    }

    @Test
    public void AvedLuunDeploysJawaCampDoallynOrTheditFromReserveDeck() {
        var scn = GetScenario();
        var aved = scn.GetLSCard("aved");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), aved);
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("camp"), scn.GetLSCard("doallyn"), scn.GetLSCard("thedit"), scn.GetLSCard("luke"));
        scn.LSUseCardAction(aved, "Deploy card from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(3, scn.LSGetADParamAsList("selectable").stream().filter("true"::equals).count());
        scn.LSChooseCard(scn.GetLSCard("thedit"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("thedit"));
    }
}
