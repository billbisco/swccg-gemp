package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("roche", "7_124");
                    put("artoo", "14_4");
                    put("xwing", "1_146");
                    put("corvette", "1_140");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
                    put("dantooine", "1_282");
                    put("lateral", "1_222");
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
    public void ArtooBraveLittleDroidStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("artoo").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.NAV_COMPUTER);
            add(Icon.EPISODE_I);
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{ add(ModelType.ASTROMECH); }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{ add(Persona.R2D2); }});
    }

    @Test
    public void ArtooBraveLittleDroidAddsTwoToPowerAndHyperspeedOfAnyStarfighterAboard() {
        var scn = GetScenario();
        //test1: starfighter
        //test2: not a capital starship
        var artoo = scn.GetLSCard("artoo");
        var xwing = scn.GetLSCard("xwing");
        var corvette = scn.GetLSCard("corvette");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, xwing, corvette);
        scn.BoardAsPassenger(xwing, artoo);
        assertEquals(5, scn.GetPower(xwing)); //test1
        assertEquals(7, scn.GetHyperspeed(xwing));
        assertEquals(5, scn.GetPower(corvette)); //test2
        scn.MoveCardsToLSHand(artoo);
        scn.BoardAsPassenger(corvette, artoo);
        assertEquals(3, scn.GetPower(xwing));
        assertEquals(5, scn.GetPower(corvette)); //test2
        assertEquals(3, scn.GetHyperspeed(corvette));
    }

        /** Artoo is aboard a starship battling a Star Destroyer; Dark Side (attacking) has just drawn battle destiny 5. */
        private void DSDrawsBattleDestiny(VirtualTableScenario scn) {
            var dantooine = scn.GetDSCard("dantooine");
            scn.MoveLocationToTable(dantooine);
            scn.MoveCardsToLocation(dantooine, scn.GetLSCard("corvette"), scn.GetDSCard("destroyer"));
            scn.MoveCardsToDSHand(scn.GetDSCard("vader"));
            scn.BoardAsPassenger(scn.GetLSCard("corvette"), scn.GetLSCard("artoo"));
            scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("vader"));
            scn.DSStartBattleAndSkipToWeaponsSegment(dantooine);
            scn.PrepareDSDestiny(5);
            scn.SkipToPowerSegment();
            scn.DSChooseYes();
            scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
            scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        }

    @Test
    public void ArtooBraveLittleDroidMayBePlacedInUsedPileToCancelOpponentsJustDrawnBattleDestiny() {
        var scn = GetScenario();
        var artoo = scn.GetLSCard("artoo");
        var corvette = scn.GetLSCard("corvette");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        DSDrawsBattleDestiny(scn);
        scn.LSUseCardAction(artoo, "Cancel battle destiny");
        scn.PassAllResponses();

        assertInZone(Zone.USED_PILE, artoo);
        assertEquals(0, scn.GetDSTotalDestiny());
        assertAtLocation(dantooine, corvette);
    }

    @Test
    public void ArtooBraveLittleDroidMayDeclineToCancelBattleDestiny() {
        var scn = GetScenario();
        var artoo = scn.GetLSCard("artoo");
        var corvette = scn.GetLSCard("corvette");

        scn.StartGame();
        DSDrawsBattleDestiny(scn);
        assertTrue(scn.LSCardActionAvailable(artoo, "Cancel battle destiny"));
        scn.PassAllResponses();

        assertTrue(scn.IsAboard(corvette, artoo));
        assertEquals(6, scn.GetDSTotalDestiny());
    }

    @Test
    public void ArtooBraveLittleDroidCannotCancelBattleDestinyAtASite() {
        var scn = GetScenario();
        var artoo = scn.GetLSCard("artoo");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, artoo, scn.GetLSFiller(1), vader);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(5);
        scn.SkipToPowerSegment();
        scn.DSChooseYes();
        scn.PassAllResponses();

        assertEquals(6, scn.GetDSTotalDestiny());
        assertAtLocation(site, artoo);
    }

    @Test
    public void ArtooBraveLittleDroidCancelsLateralDamageTargetingStarshipAtSameSystem() {
        var scn = GetScenario();
        //test1: canceled as it is played on a starship at the same system
        //test2: not when the targeted starship is at another system
        var artoo = scn.GetLSCard("artoo");
        var corvette = scn.GetLSCard("corvette");
        var xwing = scn.GetLSCard("xwing");
        var roche = scn.GetLSCard("roche");
        var dantooine = scn.GetDSCard("dantooine");
        var lateral = scn.GetDSCard("lateral");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveLocationToTable(roche);
        scn.MoveCardsToLocation(dantooine, corvette);
        scn.MoveCardsToLocation(roche, xwing);
        scn.BoardAsPassenger(corvette, artoo);
        scn.MoveCardsToDSHand(lateral);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(lateral);
        scn.DSChooseCard(roche);
        scn.DSChooseCard(xwing);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(roche, lateral)); //test2

        scn.MoveCardsToDSHand(lateral);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(lateral);
        scn.DSChooseCard(roche);
        scn.DSChooseCard(corvette);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, lateral); //test1
    }
}
