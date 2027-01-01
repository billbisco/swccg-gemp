package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_178_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("wart", "7_52");
                }},
                new HashMap<>() {{
                    put("saber", "9_178");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("obsession", "101_6");
                    put("cantina", "1_290");
                    put("sniper", "2_139");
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
    public void DarthVadersLightsaberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("saber").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.VADERS_LIGHTSABER);
        }});
    }

    @Test
    public void DarthVadersLightsaberDeploysOnVaderOnlyForFree() {
        var scn = GetScenario();
        var saber = scn.GetDSCard("saber");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, vader, tarkin);
        scn.MoveCardsToDSHand(saber);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(saber);
        assertFalse(scn.DSHasCardChoiceAvailable(tarkin));
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(vader, saber));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    /** Vader swings at Luke (defense value 4) for free and draws these two destinies. */
    private void VaderSwingsAtLuke(VirtualTableScenario scn, int first, int second) {
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetDSCard("saber");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, vader, luke);
        scn.AttachCardsTo(vader, saber);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(second);
        scn.PrepareDSDestiny(first);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(saber);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void DarthVadersLightsaberHitsWhenTotalOfTwoDestiniesExceedsDefenseValue() {
        var scn = GetScenario();
        //test1: 3 + 2 against 4
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        VaderSwingsAtLuke(scn, 3, 2);
        assertTrue(luke.isHit()); //test1
    }

    @Test
    public void DarthVadersLightsaberMissesWhenTotalOfTwoDestiniesEqualsDefenseValue() {
        var scn = GetScenario();
        //test1: 3 + 1 against 4
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        VaderSwingsAtLuke(scn, 3, 1);
        assertFalse(luke.isHit()); //test1
    }

    @Test
    public void DarthVadersLightsaberTargetsCreature() {
        var scn = GetScenario();
        //test1: Sniper lets Vader swing at a Scurrier in the control phase
        var luke = scn.GetLSCard("luke");
        var wart = scn.GetLSCard("wart");
        var saber = scn.GetDSCard("saber");
        var vader = scn.GetDSCard("vader");
        var sniper = scn.GetDSCard("sniper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, vader, luke);
        scn.AttachCardsTo(vader, saber);
        scn.MoveCardsToDSHand(sniper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToLocation(site, wart);
        scn.PrepareDSDestiny(7);
        scn.PrepareDSDestiny(7);
        scn.LSPass();
        scn.DSExpectDecision("Choose Control action");
        scn.DSPlayCard(sniper);
        scn.DSChooseCard(saber);
        scn.PassAllResponsesUntil("");
        assertTrue(scn.DSHasCardChoicesAvailable(luke, wart));
        scn.DSChooseCard(wart);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, wart); //test1
    }

    /** Vader's Obsession: Vader (power 6) moves to Luke (power 3) and duels him. Dark Side draws 0 and 0, Light Side 2 and 2. */
    private void VaderDuelsLuke(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetDSCard("saber");
        var vader = scn.GetDSCard("vader");
        var obsession = scn.GetDSCard("obsession");
        var cantina = scn.GetDSCard("cantina");
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, vader);
        scn.MoveCardsToLocation(site, luke);
        scn.AttachCardsTo(vader, saber);
        scn.MoveCardsToDSHand(obsession);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        scn.PrepareDSDestiny(0);
        scn.PrepareDSDestiny(0);
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(2);
        scn.DSMoveCard(vader, site);
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(obsession)); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPlayCard(obsession);
        scn.DSChooseCard(luke);
        scn.DSChooseCard(vader);
    }

    @Test
    public void DarthVadersLightsaberMayBeThrownDuringDuelToAddOneToEachDuelDestinyDraw() {
        var scn = GetScenario();
        //test1: 6 + 1 + 1 beats 3 + 2 + 2
        //test2: it goes to Used Pile at the end of the duel
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetDSCard("saber");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        VaderDuelsLuke(scn);
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(saber)); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(saber);
        scn.PassAllResponsesUntil("");
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponsesUntil("");
        assertInZone(Zone.LOST_PILE, luke); //test1
        assertAtLocation(site, vader);
        assertInZone(Zone.USED_PILE, saber); //test2
    }

    @Test
    public void DarthVadersLightsaberMayBeKeptDuringDuel() {
        var scn = GetScenario();
        //test1: 6 against 7
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        VaderDuelsLuke(scn);
        scn.PassAllResponsesUntil("");
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponsesUntil("");
        scn.DSDecided("temp0");
        scn.PassAllResponsesUntil("");
        assertInZone(Zone.LOST_PILE, vader); //test1
        assertAtLocation(site, luke);
    }
}
