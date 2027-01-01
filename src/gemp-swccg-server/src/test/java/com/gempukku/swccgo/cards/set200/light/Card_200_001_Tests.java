package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("aayla", "200_1");
                    put("clone", "210_9");
                    put("trooper", "1_28");
                    put("jawa", "1_12");
                    put("tusken", "1_12");
                    put("clone2", "210_9");
                }},
                new HashMap<>()
                {{
                    put("vader", "1_168");
                    put("dstrooper", "1_194");
                    put("dstrooper2", "1_194");
                    put("jawads", "1_182");
                    put("beaten", "5_163");
                    put("saber", "1_324");
                    put("blaster", "1_317");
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
    public void AaylaSecuraStatsAndKeywordsAreCorrect() {
        /**
         * Title: Aayla Secura
         * Side: Light
         * Type: Character
         * Subtype: Alien
         * Uniqueness: Unique
         * Destiny: 1
         * Deploy: 5
         * Power: 4
         * Ability: 6
         * Forfeit: 7
         * Icons: Warrior Clone Army
         * Lore: Female Twi'lek.
         * Game Text: Power +1 for each opponent's character here. When with two of your aliens (or clones), adds one
         *              battle destiny. May not be targeted by weapons unless each of your other aliens and clones
         *              present are 'hit.' Immune to You Are Beaten and attrition < 5.
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("aayla").getBlueprint();

        assertEquals("Aayla Secura", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(CardCategory.CHARACTER, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WARRIOR);
            add(Icon.CLONE_ARMY);
            add(Icon.ALIEN);
            add(Icon.VIRTUAL_SET_0);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>());
        assertEquals(Species.TWILEK, card.getSpecies());
    }

    @Test
    public void AaylaSecuraIsPowerPlusOneForEachOpponentsCharacterHere() {
        var scn = GetScenario();

        var aayla = scn.GetLSCard("aayla");
        var trooper = scn.GetLSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var dstrooper = scn.GetDSCard("dstrooper");
        var dstrooper2 = scn.GetDSCard("dstrooper2");
        var marketplace = scn.GetDSCard("starting-location");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, aayla, trooper);
        assertEquals(4, scn.GetPower(aayla));
        scn.MoveCardsToLocation(marketplace, vader, dstrooper);
        scn.MoveCardsToLocation(chasm, dstrooper2);
        assertEquals(6, scn.GetPower(aayla));
    }

    @Test
    public void AaylaSecuraAddsBattleDestinyWithTwoOfYourAliens() {
        var scn = GetScenario();

        var aayla = scn.GetLSCard("aayla");
        var jawa = scn.GetLSCard("jawa");
        var tusken = scn.GetLSCard("tusken");
        var dstrooper = scn.GetDSCard("dstrooper");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, aayla, jawa, tusken, dstrooper);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        //one for total ability 4 or more, one from Aayla
        assertEquals(2, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void AaylaSecuraAddsBattleDestinyWithTwoClones() {
        var scn = GetScenario();

        var aayla = scn.GetLSCard("aayla");
        var clone = scn.GetLSCard("clone");
        var clone2 = scn.GetLSCard("clone2");
        var dstrooper = scn.GetDSCard("dstrooper");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, aayla, clone, clone2, dstrooper);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void AaylaSecuraAddsNoBattleDestinyWithOneAlienAndOpponentsAlien() {
        var scn = GetScenario();

        var aayla = scn.GetLSCard("aayla");
        var jawa = scn.GetLSCard("jawa");
        var trooper = scn.GetLSCard("trooper");
        var jawads = scn.GetDSCard("jawads");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, aayla, jawa, trooper, jawads);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void AaylaSecuraMayNotBeTargetedByWeaponsUnlessOtherAliensAndClonesPresentAreHit() {
        var scn = GetScenario();

        var aayla = scn.GetLSCard("aayla");
        var jawa = scn.GetLSCard("jawa");
        var clone = scn.GetLSCard("clone");
        var trooper = scn.GetLSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var blaster = scn.GetDSCard("blaster");
        var dstrooper = scn.GetDSCard("dstrooper");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, aayla, jawa, clone, trooper, vader);
        scn.AttachCardsTo(vader, blaster);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        jawa.setHit(true);
        scn.DSUseCardAction(blaster);
        assertFalse(scn.DSHasCardChoiceAvailable(aayla));
        assertTrue(scn.DSHasCardChoiceAvailable(clone));
    }

    @Test
    public void AaylaSecuraMayBeTargetedByWeaponsWhenEachOtherAlienAndClonePresentIsHit() {
        var scn = GetScenario();

        var aayla = scn.GetLSCard("aayla");
        var jawa = scn.GetLSCard("jawa");
        var clone = scn.GetLSCard("clone");
        var trooper = scn.GetLSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var blaster = scn.GetDSCard("blaster");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, aayla, jawa, clone, trooper, vader);
        scn.AttachCardsTo(vader, blaster);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.BATTLE);
        jawa.setHit(true);
        clone.setHit(true);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        scn.DSUseCardAction(blaster);
        assertTrue(scn.DSHasCardChoiceAvailable(aayla));
    }

    @Test
    public void AaylaSecuraMayBeTargetedByWeaponsWithoutOtherAliensOrClonesPresent() {
        var scn = GetScenario();

        var aayla = scn.GetLSCard("aayla");
        var trooper = scn.GetLSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var blaster = scn.GetDSCard("blaster");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, aayla, trooper, vader);
        scn.AttachCardsTo(vader, blaster);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        scn.DSUseCardAction(blaster);
        assertTrue(scn.DSHasCardChoiceAvailable(aayla));
    }

    @Test
    public void AaylaSecuraIsImmuneToYouAreBeatenAndAttritionLessThanFive() {
        var scn = GetScenario();

        var aayla = scn.GetLSCard("aayla");
        var trooper = scn.GetLSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        var beaten = scn.GetDSCard("beaten");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, aayla, trooper, vader);
        scn.AttachCardsTo(vader, saber);
        scn.MoveCardsToDSHand(beaten);
        scn.DSActivateForceCheat(8);
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), aayla), scn.epsilon);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(beaten);
        assertTrue(scn.DSHasCardChoiceAvailable(trooper));
        assertFalse(scn.DSHasCardChoiceAvailable(aayla));
    }
}
