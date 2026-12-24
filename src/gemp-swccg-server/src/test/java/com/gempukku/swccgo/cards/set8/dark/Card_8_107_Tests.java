package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_107_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("operative", "7_2");
                    put("luke", "1_19");
                    put("threepio", "1_5");
                    put("looking", "8_64");
                }},
                new HashMap<>() {{
                    put("navy", "8_107");
                    put("corridor", "1_286");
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
    public void NavyTrooperStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("navy").getBlueprint();

        assertEquals("Navy Trooper", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.WARRIOR);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.TROOPER);
        }});
    }

    /** Deploys Navy Trooper to the given site. Returns the Force used. */
    private int DeployTo(VirtualTableScenario scn, PhysicalCardImpl site) {
        var navy = scn.GetDSCard("navy");
        scn.MoveCardsToDSHand(navy);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(navy);
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, navy);
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void NavyTrooperDeploysForOneLessToMobileSite() {
        var scn = GetScenario();
        var corridor = scn.GetDSCard("corridor");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        assertEquals(1, DeployTo(scn, corridor));
    }

    @Test
    public void NavyTrooperDeploysAtNormalCostToMobileSiteOnCloudCity() {
        var scn = GetScenario();
        //test1: Chasm Walkway is a mobile site on Cloud City

        scn.StartGame();
        assertEquals(2, DeployTo(scn, scn.GetLSStartingLocation())); //test1
    }

    @Test
    public void NavyTrooperDeploysAtNormalCostToSiteThatIsNotMobile() {
        var scn = GetScenario();

        scn.StartGame();
        assertEquals(2, DeployTo(scn, scn.GetDSStartingLocation()));
    }

    @Test
    public void NavyTrooperPowerIsPlusOneWhenDefendingBattleAtExteriorSite() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var navy = scn.GetDSCard("navy");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), navy, luke);
        assertEquals(1, scn.GetPower(navy));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(2, scn.GetPower(navy));
    }

    @Test
    public void NavyTrooperPowerIsPlusTwoWhenDefendingBattleAtInteriorSite() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var navy = scn.GetDSCard("navy");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), navy, luke);
        assertEquals(1, scn.GetPower(navy));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        assertEquals(3, scn.GetPower(navy));
    }

    @Test
    public void NavyTrooperPowerIsNotIncreasedWhenAttacking() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var navy = scn.GetDSCard("navy");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), navy, luke, vader);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        assertEquals(1, scn.GetPower(navy));
    }

    /** Light Side adds one battle destiny with C-3PO in the battle and is asked to draw. */
    private void AddOneBattleDestiny(VirtualTableScenario scn, boolean operativeInBattle) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("navy"), scn.GetDSCard("vader"), scn.GetLSCard("luke"), scn.GetLSCard("threepio"));
        scn.MoveCardsToLocation(operativeInBattle ? site : scn.GetLSStartingLocation(), scn.GetLSCard("operative"));
        scn.MoveCardsToLSHand(scn.GetLSCard("looking"));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.LSPlayCard(scn.GetLSCard("looking"), "Add one battle destiny");
        scn.PassAllResponses();
        scn.SkipToPowerSegment();
    }

    @Test
    public void NavyTrooperPreventsOpponentFromDrawingMoreThanOneBattleDestinyInBattleAgainstOperative() {
        var scn = GetScenario();
        //test1: after one draw it is Dark Side's turn to draw

        AddOneBattleDestiny(scn, true);
        scn.LSExpectDecision("draw 2 battle destiny (limited to 1 draw)?");
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(1);
        scn.LSChooseYes();
        scn.PassAllResponses();
        scn.DSExpectDecision("battle destiny?"); //test1
        assertEquals(1, scn.GetLSTotalDestiny());
    }

    @Test
    public void NavyTrooperDoesNotLimitBattleDestinyWithoutOperativeInBattle() {
        var scn = GetScenario();
        //test1: both destinies are drawn, 1 + 2

        AddOneBattleDestiny(scn, false);
        scn.LSExpectDecision("draw 2 battle destiny?");
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(1);
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertEquals(3, scn.GetLSTotalDestiny()); //test1
    }
}
