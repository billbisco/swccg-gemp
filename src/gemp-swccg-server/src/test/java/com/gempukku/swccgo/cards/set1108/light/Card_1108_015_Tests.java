package com.gempukku.swccgo.cards.set1108.light;

import com.gempukku.swccgo.cards.DeckSearchChoices;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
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
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1108_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("strangle", "6_76");
                    put("rescue", "2_52");
                    put("blount", "9_21");
                    put("luke", "1_19");
                    put("leia", "1108_15");
                }},
                new HashMap<>() {{
                    put("boba", "5_91");
                    put("trooper2", "1_194");
                    put("vader", "1_168");
                    put("corridor", "1_284");
                    put("jabba", "6_109");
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
    public void PrincessLeiaOrganaStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("leia").getBlueprint();
        assertEquals("Princess Leia Organa", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(0, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.LEIA);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.JABBAS_PALACE);        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void PrincessLeiaOrganaDeploysFreeOnlyAsAnEscortedCaptiveOfABountyHunterOrJabba() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var boba = scn.GetDSCard("boba");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, boba, scn.GetDSCard("vader"), scn.GetDSCard("jabba"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(leia);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.DrainLSForcePileTo(0);
        scn.LSDeployCard(leia);
        assertTrue(scn.LSHasCardChoicesAvailable(boba, scn.GetDSCard("jabba")));
        assertTrue(scn.LSHasCardChoicesNotAvailable(site, scn.GetDSCard("vader"), scn.GetLSCard("luke")));
        scn.LSChooseCard(boba);
        scn.PassAllResponses();
        assertTrue(leia.isCaptive());
        assertTrue(scn.IsAttachedTo(boba, leia));
    }

    @Test
    public void PrincessLeiaOrganaMayNotDeployWithoutJabbaOrABountyHunterOnTable() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(leia);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(leia));
    }

    /** Boba Fett (power 4, ability 3) escorts Leia (power 3), together with another Dark Side character. */
    private void strangleBobaFett(VirtualTableScenario scn, int destiny) {
        var leia = scn.GetLSCard("leia");
        var boba = scn.GetDSCard("boba");
        var strangle = scn.GetLSCard("strangle");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), boba, scn.GetDSCard("trooper2"), leia);
        scn.CaptureCardWith(boba, leia);
        scn.MoveCardsToLSHand(strangle);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("filler-01"), scn.GetLSCard("filler-02"), scn.GetLSCard("filler-03"), scn.GetLSCard("filler-04"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(strangle);
        scn.LSChooseCard(boba);
        scn.LSChooseCard(leia);
    }

    @Test
    public void PrincessLeiaOrganaStranglesAnEscortWhoIsNotAloneWithDestinyPlusOne() {
        var scn = GetScenario();
        strangleBobaFett(scn, 4);
        // 4 + 1 + Leia's power 3 = 8 > 7
        scn.PassAllResponsesUntil("Choose release option");
        scn.LSChooseRally();
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("boba")));
    }

    @Test
    public void PrincessLeiaOrganaStrangleFailsWithADestinyOfThree() {
        var scn = GetScenario();
        strangleBobaFett(scn, 3);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("boba"), scn.GetLSCard("leia")));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("boba"));
    }

    /** Lieutenant Blount releases Leia from Boba Fett with I'm Here To Rescue You; Light Side rallies her or lets her escape. */
    private void rescueLeia(VirtualTableScenario scn, boolean rally) {
        var leia = scn.GetLSCard("leia");
        var boba = scn.GetDSCard("boba");
        var corridor = scn.GetDSCard("corridor");
        var rescue = scn.GetLSCard("rescue");
        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, boba, scn.GetDSCard("trooper2"), leia, scn.GetLSCard("blount"));
        scn.CaptureCardWith(boba, leia);
        scn.MoveCardsToLSHand(rescue);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("filler-01"), scn.GetLSCard("filler-02"), scn.GetLSCard("filler-03"),
                scn.GetLSCard("luke"), scn.GetLSCard("strangle"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(6);
        scn.LSPlayCard(rescue);
        scn.LSChooseCard(scn.GetLSCard("blount"));
        scn.LSChooseCard(leia);
        scn.PassAllResponsesUntil("Choose release option");
        if (rally) {
            scn.LSChooseRally();
        }
        else {
            scn.LSChooseEscape();
        }
    }

    @Test
    public void PrincessLeiaOrganaWhenReleasedLosesHerEscortAndMayRetrieveThreeCardsExceptStrangle() {
        var scn = GetScenario();
        rescueLeia(scn, true);
        retrieveThreeCardsAndCheckTheEscortIsLost(scn);
        assertAtLocation(scn.GetDSCard("corridor"), scn.GetLSCard("leia"));
    }

    @Test
    public void PrincessLeiaOrganaAlsoLosesHerEscortAndRetrievesWhenSheEscapes() {
        var scn = GetScenario();
        rescueLeia(scn, false);
        retrieveThreeCardsAndCheckTheEscortIsLost(scn);
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("leia")));
    }

    private static void retrieveThreeCardsAndCheckTheEscortIsLost(VirtualTableScenario scn) {
        var leia = scn.GetLSCard("leia");
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(leia)); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("boba")));
        assertAtLocation(scn.GetDSCard("corridor"), scn.GetDSCard("trooper2"));
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(leia, "Retrieve three cards");
        scn.PassAllResponsesUntil("Choose card");
        assertTrue(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("luke")));
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("strangle")));
        for (String key : new String[]{"luke", "filler-01", "filler-02"}) {
            scn.LSChooseCard(scn.GetLSCard(key));
            scn.PassAllResponses();
        }
        assertEquals(lost - 3, scn.GetLSLostPileCount());
    }
}
