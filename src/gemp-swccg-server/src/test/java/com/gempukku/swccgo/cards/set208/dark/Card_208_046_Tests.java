package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_208_046_Tests {
    private static final StartingSetup DS_STARTING_INTERRUPT = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.DSChooseCard(scn.GetDSCard("know"));
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("know", "208_46");
                    put("landing", "204_52"); // Jakku: Landing Site
                    put("bow", "204_47"); // Bow To The First Order
                    put("escort", "221_28"); // Royal Escort (deploys on table, immune to Alter)
                    put("gear", "8_119"); // Biker Scout Gear (deploys on table, immune to Alter)
                    put("rumors", "223_19"); // Ominous Rumors (deploys on a site)
                    put("order", "1_210"); // Blast Door Controls (deploys on table, not immune to Alter)
                    put("shuttle", "204_55"); // Kylo Ren's Command Shuttle ([First Order] shuttle)
                    put("lambda", "8_168"); // Lambda-Class Shuttle
                    put("finalizer", "204_54"); // Finalizer
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, DS_STARTING_INTERRUPT,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void YouKnowWhatIveComeForStatsAreCorrect() {
        /**
         * Title: You Know What I've Come For
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED_OR_STARTING
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Interrupt, Episode Vii, Virtual Set 8
         * Set: Virtual Set 8
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("know").getBlueprint();

        assertEquals("You Know What I've Come For", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED_OR_STARTING, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void YouKnowWhatIveComeForStartingDeploysLandingSiteBowAndOneEffect() {
        var scn = Start();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("landing"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("bow"));
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("escort")));
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("gear")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("rumors")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("order")));
        scn.DSChooseCard(scn.GetDSCard("gear"));
        for (int i = 0; i < 10 && scn.GetCurrentPhase() != Phase.ACTIVATE; i++) {
                Step(scn);
        }
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("gear"));
        assertInHand(scn.GetDSCard("know"));
        assertFalse(scn.GetDSCard("escort").getZone() == Zone.SIDE_OF_TABLE);
    }

    private boolean MayTakeShuttle(int force) {
        var scn = Start();
        scn.DSChooseCard(scn.GetDSCard("gear"));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        if (force == 0) scn.DrainDSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn.DSCardPlayAvailable(scn.GetDSCard("know"), "shuttle");
    }

    @Test
    public void YouKnowWhatIveComeForUsesOneForceToTakeFirstOrderShuttle() {
        //test1: a [First Order] shuttle only; test2: 1 Force; test3: Used Interrupt; test4: not without Force
        assertFalse(MayTakeShuttle(0)); //test4
        assertTrue(MayTakeShuttle(1));
        var scn = Start();
        scn.DSChooseCard(scn.GetDSCard("gear"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("shuttle"), scn.GetDSCard("lambda"), scn.GetDSCard("finalizer"));
        int pile = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("know"), "shuttle");
        scn.PassAllResponses();
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("lambda"))); //test1
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("finalizer")));
        scn.DSChooseCard(scn.GetDSCard("shuttle"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("shuttle"));
        assertEquals(pile - 1, scn.GetDSForcePileCount()); //test2
        assertInZone(Zone.USED_PILE, scn.GetDSCard("know")); //test3
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.MULTIPLE_CHOICE) scn.PlayerDecided(decider, "0");
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.CARD_SELECTION && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.ARBITRARY_CARDS && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").get(scn.GetADParamAsList(decider, "selectable").indexOf("true")));
        else scn.PlayerPass(decider);
    }
}
