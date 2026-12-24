package com.gempukku.swccgo.cards.set1230.light;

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
import com.gempukku.swccgo.logic.modifiers.AddsBattleDestinyModifier;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_069_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("walex", "1230_69");
                    put("alderaan", "1_121");
                    put("tatooine", "1_127");
                    put("corvette", "1_140");
                    put("xwing", "1_146");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("avenger", "4_166");
                    put("vader", "1_168");
                    put("attack", "7_248");
                }},
                10, 10,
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
    public void StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("walex").getBlueprint();
        assertEquals("General Walex Blissex", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.DEATH_STAR_II);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void Gameplay() {
        var scn = GetScenario();
        var card = scn.GetLSCard("walex");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, card);
        assertTrue(card.getZone() == Zone.AT_LOCATION || card.getZone() == Zone.ATTACHED);
    }

    /** A battle at the Alderaan system (each of the Dark Side's battle destiny draws -1); Walex is at the Tatooine system. */
    private VirtualTableScenario BattleAtAlderaan(boolean walexPiloting) {
        var scn = GetScenario();
        var alderaan = scn.GetLSCard("alderaan");
        var tatooine = scn.GetLSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(alderaan);
        scn.MoveCardsToLocation(tatooine, scn.GetLSCard("corvette"));
        scn.MoveCardsToLocation(alderaan, scn.GetDSCard("avenger"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetDSCard("avenger"), scn.GetDSCard("vader"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
        if (walexPiloting) {
            scn.BoardAsPilot(scn.GetLSCard("corvette"), scn.GetLSCard("walex"));
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("attack"));
        scn.EnsureDSForcePile(6);
        scn.game().getModifiersEnvironment().addUntilEndOfTurnModifier(
                new AddsBattleDestinyModifier(scn.GetLSCard("luke"), 1, VirtualTableScenario.LS));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(alderaan);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(3);
        // Drawn in the opposite order: 5, then 2
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(5);
        return scn;
    }

    private void DrawUntilJustDrawn(VirtualTableScenario scn) {
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
    }

    @Test
    public void GeneralWalexBlissexAddsOneToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var corvette = scn.GetLSCard("corvette");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), corvette);
        int power = scn.GetPower(corvette);
        scn.BoardAsPilot(corvette, scn.GetLSCard("walex"));
        assertEquals(power + 1, scn.GetPower(corvette));
    }

    @Test
    public void GeneralWalexBlissexFirstBattleDestinyDrawInAnyBattleMayNotBeReduced() {
        var scn = BattleAtAlderaan(true);
        scn.DSChooseYes();
        scn.PassAllResponses();
        // Darth Vader adds 1
        assertEquals(3 + 1, scn.GetDSTotalDestiny());
    }

    @Test
    public void GeneralWalexBlissexNotPilotingDoesNotProtectBattleDestiny() {
        var scn = BattleAtAlderaan(false);
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(3 + 1 - 1, scn.GetDSTotalDestiny());
        scn.LSChooseYes();
        DrawUntilJustDrawn(scn);
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("attack")));
    }

    @Test
    public void GeneralWalexBlissexOpponentWhoCancelsLaterBattleDestinyLosesOneForce() {
        var scn = BattleAtAlderaan(true);
        var attack = scn.GetDSCard("attack");
        scn.DSChooseNo();
        scn.PassAllResponses();
        scn.LSChooseYes();
        DrawUntilJustDrawn(scn);
        assertFalse(scn.DSCardPlayAvailable(attack));
        scn.PassResponses("DESTINY_DRAWN");
        scn.PassResponses("COMPLETE_DESTINY_DRAW");
        DrawUntilJustDrawn(scn);
        assertTrue(scn.DSCardPlayAvailable(attack));
        int lost = scn.GetDSLostPileCount();
        scn.DSPlayCard(attack);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        // The lost Interrupt and the 1 Force
        assertEquals(lost + 2, scn.GetDSLostPileCount());
        assertEquals(5, scn.GetLSTotalDestiny());
    }

    @Test
    public void GeneralWalexBlissexOpponentLosesNothingForCancelingWhileWalexIsNotPiloting() {
        var scn = BattleAtAlderaan(false);
        var attack = scn.GetDSCard("attack");
        scn.DSChooseNo();
        scn.PassAllResponses();
        scn.LSChooseYes();
        DrawUntilJustDrawn(scn);
        int lost = scn.GetDSLostPileCount();
        scn.DSPlayCard(attack);
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        assertEquals(2, scn.GetLSTotalDestiny());
    }
}
