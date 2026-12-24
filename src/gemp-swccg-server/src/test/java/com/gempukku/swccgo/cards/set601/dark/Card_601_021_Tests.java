package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_601_021_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("padme", "601_55"); // Padme (makes you lose Force)
                    put("throne", "1_138"); // Yavin 4: Massassi Throne Room (not a battleground)
                    put("warroom", "1_139"); // Yavin 4: Massassi War Room (not a battleground)
                    put("communing", "216_24"); // Communing (an Epic Event)
                    put("yoda", "4_2");
                }},
                new HashMap<>() {{
                    put("oom", "601_21");
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("kessel", "1_288"); // Kessel
                    put("trooper", "1_194");
                    put("own", "9_147"); // Death Star II: Throne Room (your own non-battleground)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void OOM9StatsAreCorrect() {
        /**
         * Title: OOM-9
         * Side: Dark
         * Type: Droid
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Armor: 4
         * Forfeit: 4
         * Icons: Droid, Theed Palace, Episode I, Pilot, Presence, Legacy Block 8
         * Keywords: Leader, Officer Battle Droid
         * Set: Virtual Block 8
         * Lore: Officer battle droid who acted as a unit leader in the attack against the Gungans. Required advice from the Droid Control Ship in order to defeat the Gungan energy shield.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("oom").getBlueprint();

        assertEquals("OOM-9", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Officer battle droid who acted as a unit leader in the attack against the Gungans. Required advice from the Droid Control Ship in order to defeat the Gungan energy shield.", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.PILOT);
            add(Icon.PRESENCE);
            add(Icon.LEGACY_BLOCK_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.OFFICER_BATTLE_DROID);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void Oom9AddsTwoToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetDSCard("kessel"), scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("oom"));
        assertEquals(2 + scn.GetDSCard("destroyer").getBlueprint().getPower(), scn.GetPower(scn.GetDSCard("destroyer")), scn.epsilon);
    }

    @Test
    public void Oom9DrawsOneBattleDestinyIfUnableToOtherwise() {
        for (boolean oom : new boolean[]{true, false}) {
            var scn = Start();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
            if (oom) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("oom"));
            scn.EnsureDSForcePile(3);
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            assertEquals(oom ? 1 : 0, scn.GetDSBattleDestinyCount());
        }
    }

    private int LossToPadme(boolean battleground) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        scn.MoveCardsToLocation(battleground ? scn.GetLSStartingLocation() : scn.GetLSCard("throne"), scn.GetDSCard("oom"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("padme"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int life = scn.GetDSLifeForceRemaining();
        scn.LSUseCardAction(scn.GetLSCard("padme"), "lose");
        for (int i = 0; i < 20 && !scn.AwaitingDSControlPhaseActions(); i++) Step(scn);
        return life - scn.GetDSLifeForceRemaining();
    }

    @Test
    public void Oom9AtBattlegroundStopsForceLossToAmidala() {
        assertEquals(0, LossToPadme(true));
        assertEquals(1, LossToPadme(false));
    }

    private int Generation(VirtualTableScenario scn) {
        return Math.round(scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), VirtualTableScenario.DS));
    }

    @Test
    public void Oom9AtBattlegroundAddsOneToForceGenerationForEachOfOpponentsNonBattlegroundsAndCardsOnTheirEpicEvents() {
        //test1: none; test2: one; test3: two; test4: your own does not count; test5: a card on an Epic Event; test6: not at a battleground
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("oom"));
        int none = Generation(scn); //test1
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        assertEquals(none + 1, Generation(scn)); //test2
        scn.MoveLocationToTable(scn.GetLSCard("warroom"));
        assertEquals(none + 2, Generation(scn)); //test3
        int own = scn.GetDSIconsOnLocation(scn.GetDSCard("own"));
        scn.MoveLocationToTable(scn.GetDSCard("own"));
        assertEquals(none + 2 + own, Generation(scn)); //test4
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("communing"));
        scn.StackCardsOn(scn.GetLSCard("communing"), scn.GetLSCard("yoda"));
        assertEquals(none + 3 + own, Generation(scn)); //test5
        scn.MoveCardsToLocation(scn.GetLSCard("throne"), scn.GetDSCard("oom"));
        assertEquals(none + own, Generation(scn)); //test6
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
        else if (prompt.startsWith("Choose card to put on Lost Pile") || prompt.startsWith("Choose card to be lost")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }
}
