package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.Agenda;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Supreme Chancellor Valorum */
public class Card_12_031_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "12_31"); // Supreme Chancellor Valorum
                    put("padme", "11_8"); // Padme Naberrie
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                }},
                20, 20,
                StartingSetup.LSStartingLocation("12_75"), StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SupremeChancellorValorumStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Supreme Chancellor Valorum", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(7, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.REPUBLIC);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void SupremeChancellorValorumHasJusticeAndOrderAgendas() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        for (var agenda : Agenda.values())
            assertEquals(agenda == Agenda.JUSTICE || agenda == Agenda.ORDER, scn.game().getModifiersQuerying().hasAgenda(scn.gameState(), scn.GetLSCard("card"), agenda));
    }

    /** Dark Side draws a 5 for battle destiny against this character at Marketplace; Valorum is at the Galactic Senate or there too. */
    private VirtualTableScenario GetDestinyScenario(String character, boolean atSenate, int force) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard(character), scn.GetDSCard("tarkin"), scn.GetDSFiller(1));
        scn.MoveCardsToLocation(atSenate ? scn.GetLSStartingLocation() : site, scn.GetLSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(4);
        scn.DrainLSForcePileTo(force);
        scn.DSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(5);
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        return scn;
    }

    @Test
    public void SupremeChancellorValorumCancelsABattleDestinyJustDrawnForTwoForceWhileInASenateMajority() {
        var scn = GetDestinyScenario("padme", true, 4);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Cancel battle destiny");
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSForcePileCount());
        assertEquals(0, scn.GetUnpaidLSAttrition());
        assertTrue(scn.AwaitingLSBattleDamagePayment());
        assertEquals(0, scn.GetDSTotalDestiny());
    }

    @Test
    public void SupremeChancellorValorumCancelingIsOptional() {
        var scn = GetDestinyScenario("padme", true, 4);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn.LSDecline();
        scn.PassAllResponses();
        assertEquals(5, scn.GetDSTotalDestiny());
    }

    private boolean MayCancel(VirtualTableScenario scn) {
        scn.LSExpectDecision("DESTINY_DRAWN");
        return scn.LSCardActionAvailable(scn.GetLSCard("card"));
    }

    @Test
    public void SupremeChancellorValorumRequiresTwoForceASenateMajorityAndYourRepublicCharacterThere() {
        assertFalse(MayCancel(GetDestinyScenario("padme", true, 1)));
        assertFalse(MayCancel(GetDestinyScenario("luke", true, 4)));
        assertFalse(MayCancel(GetDestinyScenario("padme", false, 4)));
    }

    @Test
    public void SupremeChancellorValorumOpponentMayUseForceToReducePoliticsForRemainderOfTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToDSTurn();
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetLSCard("card"), "Reduce politics");
        scn.DSDecided(3);
        scn.PassAllResponses();
        var query = scn.game().getModifiersQuerying();
        assertEquals(3, force - scn.GetDSForcePileCount());
        assertEquals(5 - 3, query.getPolitics(scn.gameState(), scn.GetLSCard("card")), VirtualTableScenario.epsilon);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Reduce politics"));
        scn.SkipToLSTurn();
        assertEquals(5, query.getPolitics(scn.gameState(), scn.GetLSCard("card")), VirtualTableScenario.epsilon);
    }
}
