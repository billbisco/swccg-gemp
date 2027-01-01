package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_235_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("yoda", "4_2");
                    put("alter", "1_71");
                    put("sanctuary", "4_17");
                    put("xwing", "1_146");
                    put("cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("subjugation", "7_235");
                    put("bomber", "4_173");
                    put("bombs", "4_179");
                    put("vader", "1_168");
                    put("tie", "1_304");
                    put("field", "4_155");
                    put("anoat", "4_154");
                    put("fett", "5_91");
                    put("rifle", "5_179");
                    put("tatooine", "1_289");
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
    public void PlanetarySubjugationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("subjugation").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

        /** Dark Side attacks Luke with Boba Fett and has just drawn the given card for battle destiny. */
        private void DrawForBattleDestiny(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl drawn) {
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("subjugation"));
            scn.MoveCardsToLocation(site, scn.GetDSCard("fett"), scn.GetDSFiller(1), scn.GetLSCard("luke"));
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
            scn.MoveCardsToTopOfDSReserveDeck(drawn);
            scn.SkipToPowerSegment();
            scn.DSChooseYes();
            scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
            scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
            scn.LSPass();
        }

    @Test
    public void PlanetarySubjugationAddsUpToFiveToTIEBomberDrawnForBattleDestiny() {
        var scn = GetScenario();
        //test1: any amount from 1 to 5 may be chosen
        //test2: the amount chosen is added to the bomber's destiny of 0
        var subjugation = scn.GetDSCard("subjugation");
        var bomber = scn.GetDSCard("bomber");

        scn.StartGame();
        DrawForBattleDestiny(scn, bomber);
        scn.DSUseCardAction(subjugation, "Add up to 5");
        assertEquals(1, scn.DSGetChoiceMin()); //test1
        assertEquals(5, scn.DSGetChoiceMax());
        scn.DSDecided(3);
        scn.PassAllResponses();

        assertEquals(3, scn.GetDSTotalDestiny()); //test2
    }

    @Test
    public void PlanetarySubjugationMayDeclineToAddToTIEBomberDestiny() {
        var scn = GetScenario();
        var subjugation = scn.GetDSCard("subjugation");
        var bomber = scn.GetDSCard("bomber");

        scn.StartGame();
        DrawForBattleDestiny(scn, bomber);
        assertTrue(scn.DSCardActionAvailable(subjugation, "Add up to 5"));
        scn.PassAllResponses();

        assertEquals(0, scn.GetDSTotalDestiny());
    }

    @Test
    public void PlanetarySubjugationDoesNotAddToOtherCardsDrawnForBattleDestiny() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        DrawForBattleDestiny(scn, tie);
        assertFalse(scn.DSDecisionAvailable("Just drew"));
        scn.PassAllResponses();

        assertEquals(1, scn.GetDSTotalDestiny());
    }

    @Test
    public void PlanetarySubjugationAddsUpToFiveToTIEBomberDrawnForWeaponDestiny() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var subjugation = scn.GetDSCard("subjugation");
        var bomber = scn.GetDSCard("bomber");
        var fett = scn.GetDSCard("fett");
        var rifle = scn.GetDSCard("rifle");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(subjugation);
        scn.MoveCardsToLocation(site, fett, luke);
        scn.AttachCardsTo(fett, rifle);
        scn.DSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.MoveCardsToTopOfDSReserveDeck(bomber);
        scn.DSUseCardAction(rifle);
        scn.DSChooseCard(luke);
        scn.PassForceUseResponses();
        scn.PassResponses("Fire ");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.LSPass();
        scn.DSUseCardAction(subjugation, "Add up to 5");
        scn.DSDecided(5);
        scn.PassAllResponses();
        assertTrue(luke.isHit());
    }

    @Test
    public void PlanetarySubjugationLeavesAsteroidSanctuaryAloneOnlyWhileOpponentsStarshipIsPresentWithIt() {
        var scn = GetScenario();
        //test1: it deploys and stays while a Light Side starship is present
        //test2: it is canceled once that starship is gone
        var sanctuary = scn.GetLSCard("sanctuary");
        var xwing = scn.GetLSCard("xwing");
        var subjugation = scn.GetDSCard("subjugation");
        var field = scn.GetDSCard("field");
        var anoat = scn.GetDSCard("anoat");

        scn.StartGame();
        scn.MoveLocationToTable(anoat);
        scn.MoveLocationToTable(field);
        scn.MoveCardsToDSSideOfTable(subjugation);
        scn.MoveCardsToLocation(field, xwing);
        scn.MoveCardsToLSHand(sanctuary);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(sanctuary);
        scn.LSChooseCard(field);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(field, sanctuary)); //test1

        scn.MoveCardsToLocation(anoat, xwing);
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, sanctuary); //test2
    }

    @Test
    public void PlanetarySubjugationAddsOneToProtonBombsWeaponDestiny() {
        var scn = GetScenario();
        var cantina = scn.GetLSCard("cantina");
        var subjugation = scn.GetDSCard("subjugation");
        var bomber = scn.GetDSCard("bomber");
        var bombs = scn.GetDSCard("bombs");
        var tatooine = scn.GetDSCard("tatooine");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToDSSideOfTable(subjugation);
        scn.MoveCardsToLocation(tatooine, bomber);
        scn.AttachCardsTo(bomber, bombs);
        scn.MoveCardsToLocation(cantina, vader);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(4);
        scn.DSForceDrainAt(tatooine);
        scn.LSPass();
        scn.DSUseCardAction(bombs, "Fire Proton Bombs");
        scn.DSChooseCard(cantina);
        scn.PassResponses("Fire Proton Bombs");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.LSPass();
        scn.DSUseCardAction(subjugation, "Add 1");
        scn.PassAllResponses();
        assertTrue(cantina.isCollapsed());
    }

    @Test
    public void PlanetarySubjugationIsImmuneToAlter() {
        var scn = GetScenario();
        var alter = scn.GetLSCard("alter");
        var yoda = scn.GetLSCard("yoda");
        var subjugation = scn.GetDSCard("subjugation");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(subjugation);
        scn.MoveCardsToLSHand(alter);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), yoda);
        scn.SkipToLSTurn(Phase.DEPLOY);

        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(alter));
    }
}
