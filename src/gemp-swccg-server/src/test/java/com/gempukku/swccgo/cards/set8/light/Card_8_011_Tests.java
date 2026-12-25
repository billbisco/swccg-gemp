package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "8_11");
                    put("forest", "8_72");
                    put("trail", "8_75");
                    put("hut", "8_71");
                    put("wicket", "8_32");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                15, 15,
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
    public void EwokSentryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertTrue(card.hasPowerAttribute());
        assertEquals(0, card.getPower(), scn.epsilon);
        assertTrue(card.hasAbilityAttribute());
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertTrue(card.hasForfeitAttribute());
        assertEquals(1, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
    }

    @Test
    public void EwokSentryDeploysOnlyOnEndorWithPowerAndForfeitPerLightSideIcon() {
        var scn = GetScenario();
        //test1: not to Tatooine or Bespin
        //test2: +2 at a site with two Light Side icons, +0 elsewhere
        var sentry = scn.GetLSCard("card");
        var forest = scn.GetLSCard("forest");
        scn.StartGame();
        scn.MoveCardsToLSHand(sentry);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(sentry)); //test1
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveLocationToTable(forest);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCardAndPassResponses(sentry, forest);
        assertAtLocation(forest, sentry);
        assertEquals(0 + 2, scn.GetPower(sentry)); //test2
        assertEquals(1 + 2, scn.GetForfeit(sentry));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), sentry);
        assertEquals(0, scn.GetPower(sentry));
        assertEquals(1, scn.GetForfeit(sentry));
    }

    @Test
    public void EwokSentryMayDeployAsReact() {
        var scn = GetScenario();
        var sentry = scn.GetLSCard("card");
        var forest = scn.GetLSCard("forest");
        scn.StartGame();
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, scn.GetLSCard("han"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(sentry);
        scn.EnsureLSForcePile(4);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(forest);
        scn.LSUseCardAction(sentry, "react");
        scn.LSChooseCard(forest);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(sentry));
    }

    private boolean MayMoveAsReactToBattleWith(VirtualTableScenario scn, PhysicalCardImpl ally) {
        var sentry = scn.GetLSCard("card");
        var forest = scn.GetLSCard("forest");
        var trail = scn.GetLSCard("trail");
        scn.StartGame();
        scn.MoveLocationToTable(forest);
        scn.MoveLocationToTable(trail);
        assertTrue(scn.IsAdjacentTo(forest, trail));
        scn.MoveCardsToLocation(forest, ally, scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(trail, sentry);
        scn.EnsureDSForcePile(4);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(forest);
        return scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(sentry, "react");
    }

    @Test
    public void EwokSentryMovesAsReactForFreeOnlyToBattleWithYourUniqueEwok() {
        //test1: Wicket is a unique Ewok; the move uses no Force
        //test2: Han is not an Ewok
        var scn = GetScenario();
        var sentry = scn.GetLSCard("card");
        assertTrue(MayMoveAsReactToBattleWith(scn, scn.GetLSCard("wicket"))); //test1
        int before = scn.GetLSForcePileCount();
        scn.LSUseCardAction(sentry, "react");
        scn.LSChooseCard(scn.GetLSCard("forest"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("forest"), sentry);
        assertEquals(before, scn.GetLSForcePileCount()); //test1
        var scn2 = GetScenario();
        assertFalse(MayMoveAsReactToBattleWith(scn2, scn2.GetLSCard("han"))); //test2
    }
}
