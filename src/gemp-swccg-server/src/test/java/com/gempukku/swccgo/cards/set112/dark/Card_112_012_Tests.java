package com.gempukku.swccgo.cards.set112.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_112_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lando", "5_5");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("passages", "112_12");
                    put("chamber", "6_162");
                    put("cantina", "1_290");
                    put("alien", "2_102");
                    put("trooper", "1_194");
                    put("dslando", "5_99");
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
    public void LowerPassagesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("passages").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JPSD, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JABBAS_PALACE_SITE);
        }});
        assertEquals(Title.Tatooine, card.getSystemName());
    }

    @Test
    public void LowerPassagesHasTwoDarkSideForceIconsAndOneLightSideForceIcon() {
        var scn = GetScenario();
        var passages = scn.GetDSCard("passages");

        scn.StartGame();
        scn.MoveLocationToTable(passages);
        assertEquals(2, scn.GetDSIconsOnLocation(passages));
        assertEquals(1, scn.GetLSIconsOnLocation(passages));
    }

    private void JabbasPalace(VirtualTableScenario scn) {
        var passages = scn.GetDSCard("passages");
        var chamber = scn.GetDSCard("chamber");
        var cantina = scn.GetDSCard("cantina");
        scn.MoveLocationToTable(chamber);
        scn.MoveLocationToTable(passages);
        scn.MoveLocationToTable(cantina);
    }

    @Test
    public void LowerPassagesYourAlienMovesFromHereToAnyJabbasPalaceSiteInYourMovePhase() {
        var scn = GetScenario();
        //test1: only an alien; only to a Jabba's Palace site
        var passages = scn.GetDSCard("passages");
        var chamber = scn.GetDSCard("chamber");
        var cantina = scn.GetDSCard("cantina");
        var alien = scn.GetDSCard("alien");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        JabbasPalace(scn);
        scn.MoveCardsToLocation(passages, alien, trooper);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(passages, "Move from here");
        scn.DSChooseCard(passages);
        assertFalse(scn.DSHasCardChoiceAvailable(cantina));
        scn.DSChooseCard(chamber);
        assertFalse(scn.DSHasCardChoiceAvailable(trooper)); //test1
        scn.DSChooseCard(alien);
        scn.PassAllResponses();
        assertAtLocation(chamber, alien);
        assertAtLocation(passages, trooper);
    }

    @Test
    public void LowerPassagesYourAlienMovesFromAnyJabbasPalaceSiteToHereInYourMovePhase() {
        var scn = GetScenario();
        var passages = scn.GetDSCard("passages");
        var chamber = scn.GetDSCard("chamber");
        var cantina = scn.GetDSCard("cantina");
        var alien = scn.GetDSCard("alien");
        var dslando = scn.GetDSCard("dslando");

        scn.StartGame();
        JabbasPalace(scn);
        scn.MoveCardsToLocation(chamber, alien);
        scn.MoveCardsToLocation(cantina, dslando);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(passages, "to here");
        scn.DSChooseCard(chamber);
        scn.DSChooseCard(passages);
        scn.DSChooseCard(alien);
        scn.PassAllResponses();
        assertAtLocation(passages, alien);
        assertAtLocation(cantina, dslando);
    }

    @Test
    public void LowerPassagesDoesNotMoveOtherCharactersOrMoveOutsideYourMovePhase() {
        var scn = GetScenario();
        var passages = scn.GetDSCard("passages");
        var alien = scn.GetDSCard("alien");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        JabbasPalace(scn);
        scn.MoveCardsToLocation(passages, trooper);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(passages, "Move"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.MoveCardsToLocation(passages, alien);
        scn.LSPass();
        scn.DSExpectDecision("Choose Move action");
        assertFalse(scn.DSCardActionAvailable(passages, "Move"));
    }

    @Test
    public void LowerPassagesLandoHereCancelsOpponentsGameText() {
        var scn = GetScenario();
        //test1: Dark Side's own Lando does not
        var lando = scn.GetLSCard("lando");
        var passages = scn.GetDSCard("passages");
        var alien = scn.GetDSCard("alien");
        var dslando = scn.GetDSCard("dslando");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        JabbasPalace(scn);
        scn.MoveCardsToLocation(passages, alien, dslando);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToLocation(chasm, dslando);
        scn.MoveCardsToLocation(passages, lando);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(passages, "Move"));
    }

    @Test
    public void LowerPassagesLightSideForceDrainHereIsMinusOne() {
        var scn = GetScenario();
        //test1: 2 - 1
        var luke = scn.GetLSCard("luke");
        var passages = scn.GetDSCard("passages");

        scn.StartGame();
        JabbasPalace(scn);
        scn.MoveCardsToLocation(passages, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(passages);
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal()); //test1
    }

    @Test
    public void LowerPassagesDarkSideForceDrainHereIsNotReduced() {
        var scn = GetScenario();
        var passages = scn.GetDSCard("passages");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        JabbasPalace(scn);
        scn.MoveCardsToLocation(passages, trooper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(passages);
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }
}
