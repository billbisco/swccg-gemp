package com.gempukku.swccgo.cards.set1230.light;

import com.gempukku.swccgo.cards.DeckSearchChoices;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_065_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("aved", "1230_65");
                    put("kalit", "6_22");
                    put("jawa", "1_12");
                    put("crawler", "1_150");
                    put("camp", "1_131");
                    put("doallyn", "6_38");
                    put("thedit", "7_45");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("dsjawa", "1_182");
                    put("vader", "1_168");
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
    public void StatsIconsAndKeywordsAreCorrect() {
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
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void Gameplay() {
        var scn = GetScenario();
        var card = scn.GetLSCard("aved");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, card);
        assertTrue(card.getZone() == Zone.AT_LOCATION || card.getZone() == Zone.ATTACHED);
    }

    @Test
    public void AvedLuunDeploysOnlyOnTatooine() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("aved"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        scn.LSDeployCard(scn.GetLSCard("aved"));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("aved"));
    }

    private int LightBattleDestinies(boolean kalitHere) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("aved"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(kalitHere ? site : scn.GetLSStartingLocation(), scn.GetLSCard("kalit"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void AvedLuunAddsOneBattleDestinyWithKalit() {
        assertEquals(LightBattleDestinies(false) + 1, LightBattleDestinies(true));
    }

    @Test
    public void AvedLuunMakesYourJawasAndSandcrawlersDestinyPlusTwo() {
        var scn = GetScenario();
        scn.StartGame();
        int jawa = scn.GetDestiny(scn.GetLSCard("jawa"));
        int crawler = scn.GetDestiny(scn.GetLSCard("crawler"));
        int theirs = scn.GetDestiny(scn.GetDSCard("dsjawa"));
        int luke = scn.GetDestiny(scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("aved"));
        assertEquals(jawa + 2, scn.GetDestiny(scn.GetLSCard("jawa")));
        assertEquals(crawler + 2, scn.GetDestiny(scn.GetLSCard("crawler")));
        assertEquals(theirs, scn.GetDestiny(scn.GetDSCard("dsjawa")));
        assertEquals(luke, scn.GetDestiny(scn.GetLSCard("luke")));
    }

    @Test
    public void AvedLuunDeploysJawaCampDoallynOrTheditFromReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("aved"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("aved")));
        scn.LSActivateForceCheat(5);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("camp"), scn.GetLSCard("doallyn"), scn.GetLSCard("thedit"), scn.GetLSCard("kalit"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSUseCardAction(scn.GetLSCard("aved"), "Deploy card from Reserve Deck");
        scn.PassAllResponses();
        assertTrue(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("camp")));
        assertTrue(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("thedit")));
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("kalit")));
        scn.LSChooseCard(scn.GetLSCard("doallyn"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("doallyn"));
    }
}
