package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_094_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("mace", "12_13");
                    put("kenobi", "1_21");
                    put("approach", "5_42");
                }},
                new HashMap<>()
                {{
                    put("revenge", "601_94");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("menace", "12_139");
                    put("executorvader", "9_113");
                    put("tusken", "1_196");
                    put("visage", "4_135");
                }},
                10,
                10,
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
    public void RevengeOfTheSithStatsAndKeywordsAreCorrect() {
        /**
         * Title: Revenge Of The Sith
         * Side: Dark
         * Type: Effect
         * Uniqueness: Unique
         * Destiny: 6
         * Icons: Cloud City Limited|Cloud City
         * Lore: A symbol of the Dark Lord of the Sith, and of the seductive power of the dark side. '''Hologram'''.
         * Game Text: Deploy on Vader. [Coruscant] holograms are lost. Opponent may not add destiny draws to total
         *              power or attrition here. While with a Skywalker or Jedi, Vader’s defense value is +2 (maximum
         *              of 8) and his immunity to attrition is +2. When Vader leaves table, place Effect in Used
         *              Pile. [Immune to Alter]
         */
        var scn = GetScenario();

        var card = scn.GetDSCard("revenge").getBlueprint();

        assertEquals("Revenge Of The Sith", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.EFFECT, card.getCardCategory());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.HOLOGRAM);
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void RevengeOfTheSithDeploysOnVaderOnly() {
        var scn = GetScenario();

        var revenge = scn.GetDSCard("revenge");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSHand(revenge);
        scn.MoveCardsToLocation(marketplace, vader, trooper);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(revenge);
        assertFalse(scn.DSHasCardChoiceAvailable(trooper));
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(vader, revenge));
    }

    @Test
    public void RevengeOfTheSithMakesCoruscantHologramsLost() {
        var scn = GetScenario();

        var revenge = scn.GetDSCard("revenge");
        var vader = scn.GetDSCard("vader");
        var menace = scn.GetDSCard("menace");
        var visage = scn.GetDSCard("visage");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, vader);
        scn.MoveCardsToDSSideOfTable(menace, visage);
        scn.AttachCardsTo(vader, revenge);
        scn.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.LOST_PILE, menace);
        assertInZone(Zone.SIDE_OF_TABLE, visage);
        assertTrue(scn.IsAttachedTo(vader, revenge));
    }

    @Test
    public void RevengeOfTheSithAddsToDefenseAndImmunityWhileWithSkywalkerOrJedi() {
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");
        var rebel = scn.GetLSCard("rebel");
        var mace = scn.GetLSCard("mace");
        var revenge = scn.GetDSCard("revenge");
        var vader = scn.GetDSCard("vader");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, vader);
        int defense = scn.GetDefense(vader);
        float immunity = scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), vader);
        scn.AttachCardsTo(vader, revenge);
        //test1: alone or with another Rebel
        scn.MoveCardsToLocation(marketplace, rebel);
        assertEquals(defense, scn.GetDefense(vader));
        assertEquals(immunity, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), vader), scn.epsilon);
        //test2: with a Skywalker
        scn.MoveCardsToLocation(marketplace, luke);
        assertEquals(defense + 2, scn.GetDefense(vader));
        assertEquals(immunity + 2, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), vader), scn.epsilon);
        //test3: with a Jedi
        scn.MoveCardsToLSHand(luke);
        assertEquals(defense, scn.GetDefense(vader));
        scn.MoveCardsToLocation(marketplace, mace);
        assertEquals(defense + 2, scn.GetDefense(vader));
        assertEquals(immunity + 2, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), vader), scn.epsilon);
    }

    @Test
    public void RevengeOfTheSithGoesToUsedPileWhenVaderIsLost() {
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");
        var rebel = scn.GetLSCard("rebel");
        var mace = scn.GetLSCard("mace");
        var kenobi = scn.GetLSCard("kenobi");
        var revenge = scn.GetDSCard("revenge");
        var vader = scn.GetDSCard("vader");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, vader, luke, rebel, mace, kenobi);
        scn.AttachCardsTo(vader, revenge);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        assertTrue(scn.AwaitingDSBattleDamagePayment());
        scn.DSPayBattleDamageFromCardInPlay(vader);
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, vader);
        assertInZone(Zone.USED_PILE, revenge);
    }

    @Test
    public void RevengeOfTheSithStaysWithVaderWhenHeIsElsewhere() {
        var scn = GetScenario();

        var revenge = scn.GetDSCard("revenge");
        var vader = scn.GetDSCard("vader");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, vader);
        scn.AttachCardsTo(vader, revenge);
        scn.SkipToPhase(Phase.CONTROL);
        //moving Vader keeps the Effect on him
        scn.MoveCardsToLocation(scn.GetLSCard("starting-location"), vader);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(vader, revenge));
    }

    @Test
    public void RevengeOfTheSithStopsOpponentFromAddingDestinyDrawToPower() {
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");
        var approach = scn.GetLSCard("approach");
        var revenge = scn.GetDSCard("revenge");
        var vader = scn.GetDSCard("vader");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, vader, luke);
        scn.AttachCardsTo(vader, revenge);
        scn.MoveCardsToLSHand(approach);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        assertFalse(scn.LSAnyDecisionsAvailable());
    }

    @Test
    public void RevengeOfTheSithDoesNotStopDestinyDrawToPowerWhereVaderIsNot() {
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");
        var approach = scn.GetLSCard("approach");
        var revenge = scn.GetDSCard("revenge");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, trooper, luke);
        scn.MoveCardsToLocation(scn.GetLSCard("starting-location"), vader);
        scn.AttachCardsTo(vader, revenge);
        scn.MoveCardsToLSHand(approach);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        assertTrue(scn.LSCardPlayAvailable(approach));
    }
}
