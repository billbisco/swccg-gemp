package com.gempukku.swccgo.cards.set1100.dark;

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
import static org.junit.Assert.assertTrue;

public class Card_1100_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sanctuary", "4_17");
                    put("field", "4_81");
                    put("swindled", "11_32");
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("biggs", "1_3");
                    put("kessel", "1_126");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("starting", "13_69");
                    put("trooper", "1_194");
                    put("dsswindled", "11_91");
                    put("corridor", "1_284");
                    put("cantina", "1_290");
                    put("shield", "1100_11");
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
    public void ComeHereYouBigCowardStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shield").getBlueprint();

        assertEquals("Come Here You Big Coward", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SHIELDS, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ComeHereYouBigCowardPlaysOnTable() {
        var scn = GetScenario();
        var shield = scn.GetDSCard("shield");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(shield);
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }

    @Test
    public void ComeHereYouBigCowardPlaysOnTableFromUnderAStartingEffectForFree() {
        var scn = GetScenario();
        var shield = scn.GetDSCard("shield");
        var starting = scn.GetDSCard("starting");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(starting);
        scn.StackCardsOn(starting, shield);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DrainDSForcePileTo(0);
        scn.DSUseCardAction(starting, "Defensive Shield");
        scn.DSChooseCard(shield);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }

    /**
     * The shield is on table and Luke is alone at Detention Block Corridor, which has no Light Side icons and so is not
     * a battleground. Marketplace, Chasm Walkway and Cantina are battlegrounds.
     */
    private void setUpTable(VirtualTableScenario scn, boolean youOccupyABattleground, int opponentsBattlegrounds) {
        var corridor = scn.GetDSCard("corridor");
        var cantina = scn.GetDSCard("cantina");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(corridor, scn.GetLSCard("luke"));
        if (youOccupyABattleground) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        }
        if (opponentsBattlegrounds > 0) {
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        }
        if (opponentsBattlegrounds > 1) {
            scn.MoveCardsToLocation(cantina, scn.GetLSCard("biggs"));
        }
    }

    @Test
    public void ComeHereYouBigCowardCancelsOpponentsForceDrainAtNonBattleground() {
        var scn = GetScenario();
        setUpTable(scn, true, 1);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSCard("corridor"));
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertEquals(0, scn.GetDSLostPileCount());
    }

    @Test
    public void ComeHereYouBigCowardLetsOpponentDrainAtNonBattlegroundWhileTheyOccupyTwoBattlegrounds() {
        var scn = GetScenario();
        setUpTable(scn, true, 2);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSCard("corridor"));
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
    }

    @Test
    public void ComeHereYouBigCowardLetsOpponentDrainAtNonBattlegroundWhileYouOccupyNoBattleground() {
        var scn = GetScenario();
        setUpTable(scn, false, 1);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSCard("corridor"));
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
    }

    @Test
    public void ComeHereYouBigCowardDoesNotCancelOpponentsForceDrainAtABattleground() {
        var scn = GetScenario();
        setUpTable(scn, true, 1);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
    }

    /** Light Side plays You Swindled Me! and Dark Side makes both players retrieve: Dark Side 1 Force, Light Side 3. */
    private void bothPlayersRetrieve(VirtualTableScenario scn) {
        var swindled = scn.GetLSCard("swindled");
        scn.MoveCardsToLSHand(swindled);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("filler-01"), scn.GetLSCard("filler-02"), scn.GetLSCard("filler-03"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("filler-01"));
        scn.LSPlayCard(swindled);
        scn.PassAllResponsesUntil("Choose effect");
        scn.DSChoose("Retrieve 1 Force");
        scn.PassAllResponses();
    }

    @Test
    public void ComeHereYouBigCowardCancelsOpponentsRetrievalButNotYours() {
        var scn = GetScenario();
        setUpTable(scn, true, 1);
        bothPlayersRetrieve(scn);
        assertEquals(3 + 1, scn.GetLSLostPileCount());
        assertEquals(0, scn.GetDSLostPileCount());
    }

    @Test
    public void ComeHereYouBigCowardLetsOpponentRetrieveWhileTheyOccupyTwoBattlegrounds() {
        var scn = GetScenario();
        setUpTable(scn, true, 2);
        bothPlayersRetrieve(scn);
        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void ComeHereYouBigCowardLetsOpponentRetrieveWhileYouOccupyNoBattleground() {
        var scn = GetScenario();
        setUpTable(scn, false, 1);
        bothPlayersRetrieve(scn);
        assertEquals(1, scn.GetLSLostPileCount());
    }

    private void opponentDeploysAsteroidSanctuary(VirtualTableScenario scn) {
        var sanctuary = scn.GetLSCard("sanctuary");
        var field = scn.GetLSCard("field");
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveLocationToTable(field);
        scn.MoveCardsToLocation(field, scn.GetLSCard("xwing"));
        scn.MoveCardsToLSHand(sanctuary);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(sanctuary);
        scn.LSChooseCard(field);
        scn.PassAllResponses();
    }

    @Test
    public void ComeHereYouBigCowardCancelsAsteroidSanctuaryBeingDeployed() {
        var scn = GetScenario();
        setUpTable(scn, true, 0);
        opponentDeploysAsteroidSanctuary(scn);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("sanctuary"));
    }

    @Test
    public void ComeHereYouBigCowardCancelsAsteroidSanctuaryOnTableOnceTheConditionIsMet() {
        var scn = GetScenario();
        var trooper = scn.GetDSCard("trooper");
        setUpTable(scn, false, 0);
        opponentDeploysAsteroidSanctuary(scn);
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("field"), scn.GetLSCard("sanctuary")));

        scn.MoveCardsToDSHand(trooper);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCardAndPassResponses(trooper, scn.GetDSStartingLocation());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("sanctuary"));
    }
}
