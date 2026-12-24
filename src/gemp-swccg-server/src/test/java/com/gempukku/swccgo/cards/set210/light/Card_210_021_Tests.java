package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_210_021_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("tribe", "210_21");
                    put("han", "1_11");
                    put("luke", "9_24");
                    put("chewie", "7_50");
                    put("wookiee", "7_50");
                    put("spearman", "8_12");
                    put("threepio", "1_5");
                    put("snowtrooper", "1_28");
                    put("greedo", "6_5");
                    put("village", "8_73");
                    put("trail", "8_75");
                    put("chewbacca", "2_3");
                    put("plainrebel", "1_28");
                }},
                new HashMap<>()
                {{
                    put("trooper", "1_194");
                    put("vader", "1_168");
                    put("snoova", "10_48");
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
    public void PartOfTheTribeStatsAndKeywordsAreCorrect() {
        /**
         * Title: Part Of The Tribe
         * Side: Light
         * Type: Effect
         * Uniqueness: Unique
         * Destiny: 6
         * Lore: Wookiees are known to be creatures of great emotion and are very protective of family and friends. Chewbacca has come to treat Luke as a member of his own family.
         * Game Text: Deploy on your non-alien, non-Jedi character. When deployed, choose a species of an alien here.
         *              Character gains that species. Aliens of that species may deploy (for -1 Force if non-unique)
         *              or move here as a ‘react’. While on Endor, adds one [Light Side Force] icon.
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("tribe").getBlueprint();

        assertEquals("Part Of The Tribe", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.EFFECT, card.getCardCategory());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_10);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void PartOfTheTribeDeploysOnYourNonAlienNonJediCharacterWithAlien() {
        var scn = GetScenario();

        var tribe = scn.GetLSCard("tribe");
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");
        var wookiee = scn.GetLSCard("wookiee");
        var plainrebel = scn.GetLSCard("plainrebel");
        var chewbacca = scn.GetLSCard("chewbacca");
        var trooper = scn.GetDSCard("trooper");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSHand(tribe);
        scn.MoveCardsToLocation(chasm, han, luke, wookiee, chewbacca, trooper);
        scn.MoveCardsToLocation(scn.GetDSCard("starting-location"), plainrebel);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(tribe);
        //test1: your non-alien, non-Jedi character with an alien
        assertTrue(scn.LSHasCardChoiceAvailable(han));
        //test2: not a Jedi, an alien, a character without an alien or an opponent's character
        assertFalse(scn.LSHasCardChoiceAvailable(luke));
        assertFalse(scn.LSHasCardChoiceAvailable(wookiee));
        assertFalse(scn.LSHasCardChoiceAvailable(chewbacca));
        assertFalse(scn.LSHasCardChoiceAvailable(plainrebel));
        assertFalse(scn.LSHasCardChoiceAvailable(trooper));
    }

    @Test
    public void PartOfTheTribeLetsYouChooseSpeciesOfAlienHere() {
        var scn = GetScenario();

        var tribe = scn.GetLSCard("tribe");
        var han = scn.GetLSCard("han");
        var wookiee = scn.GetLSCard("wookiee");
        var spearman = scn.GetLSCard("spearman");
        var snoova = scn.GetDSCard("snoova");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSHand(tribe);
        scn.MoveCardsToLocation(chasm, han, wookiee, spearman);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(tribe);
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetMultipleChoices().size());
        scn.LSChoose("Ewok");
        scn.PassAllResponses();
        assertTrue(Filters.Ewok.accepts(scn.game(), han));
        assertFalse(Filters.Wookiee.accepts(scn.game(), han));
    }

    private void DeployTribeOnHan(VirtualTableScenario scn, PhysicalCardImpl location, PhysicalCardImpl alien, String species) {
        var han = scn.GetLSCard("han");
        var tribe = scn.GetLSCard("tribe");
        scn.MoveCardsToLSHand(tribe);
        scn.MoveCardsToLocation(location, han, alien);
        scn.LSActivateForceCheat(12);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(tribe);
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        scn.LSChoose(species);
        scn.PassAllResponses();
    }

    @Test
    public void PartOfTheTribeLetsNonUniqueAlienDeployAsReactForOneLessForce() {
        var scn = GetScenario();

        var tribe = scn.GetLSCard("tribe");
        var chewie = scn.GetLSCard("chewie");
        var wookiee = scn.GetLSCard("wookiee");
        var spearman = scn.GetLSCard("spearman");
        var vader = scn.GetDSCard("vader");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        DeployTribeOnHan(scn, chasm, wookiee, "Wookiee");
        scn.MoveCardsToLSHand(chewie, spearman);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToLocation(chasm, vader);
        scn.SkipToPhase(Phase.BATTLE);
        int force = scn.GetLSForcePileCount();
        scn.DSInitiateBattle(chasm);
        scn.LSUseCardAction(tribe);
        scn.PassAllResponses();
        //the Ewok was no choice
        assertInHand(spearman);
        assertTrue(scn.IsParticipatingInBattle(chewie));
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void PartOfTheTribeLetsUniqueAlienDeployAsReactForFullCost() {
        var scn = GetScenario();

        var tribe = scn.GetLSCard("tribe");
        var wookiee = scn.GetLSCard("wookiee");
        var chewbacca = scn.GetLSCard("chewbacca");
        var vader = scn.GetDSCard("vader");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        DeployTribeOnHan(scn, chasm, wookiee, "Wookiee");
        scn.MoveCardsToLSHand(chewbacca);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToLocation(chasm, vader);
        scn.SkipToPhase(Phase.BATTLE);
        int force = scn.GetLSForcePileCount();
        scn.DSInitiateBattle(chasm);
        scn.LSUseCardAction(tribe, "unique alien");
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(chewbacca));
        assertEquals(force - 4, scn.GetLSForcePileCount());
    }

    @Test
    public void PartOfTheTribeLetsAlienMoveHereAsReact() {
        var scn = GetScenario();

        var tribe = scn.GetLSCard("tribe");
        var wookiee = scn.GetLSCard("wookiee");
        var chewie = scn.GetLSCard("chewie");
        var spearman = scn.GetLSCard("spearman");
        var village = scn.GetLSCard("village");
        var trail = scn.GetLSCard("trail");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();

        scn.MoveLocationToTable(village);
        scn.MoveLocationToTable(trail);
        DeployTribeOnHan(scn, village, wookiee, "Wookiee");
        scn.MoveCardsToLocation(trail, chewie, spearman);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToLocation(village, vader);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(village);
        scn.LSUseCardAction(tribe);
        assertTrue(scn.LSHasCardChoiceAvailable(chewie));
        assertFalse(scn.LSHasCardChoiceAvailable(spearman));
        scn.LSChooseCard(chewie);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(chewie));
    }

    @Test
    public void PartOfTheTribeAddsLightSideForceIconOnlyOnEndor() {
        var scn = GetScenario();

        var tribe = scn.GetLSCard("tribe");
        var han = scn.GetLSCard("han");
        var wookiee = scn.GetLSCard("wookiee");
        var village = scn.GetLSCard("village");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveLocationToTable(village);
        int villageIcons = scn.GetIconCount(village, Icon.LIGHT_FORCE);
        int chasmIcons = scn.GetIconCount(chasm, Icon.LIGHT_FORCE);
        DeployTribeOnHan(scn, village, wookiee, "Wookiee");
        //test1: on Endor
        assertEquals(villageIcons + 1, scn.GetIconCount(village, Icon.LIGHT_FORCE));
        //test2: not on Endor
        scn.MoveCardsToLocation(chasm, han);
        scn.LSPass();
        assertEquals(villageIcons, scn.GetIconCount(village, Icon.LIGHT_FORCE));
        assertEquals(chasmIcons, scn.GetIconCount(chasm, Icon.LIGHT_FORCE));
    }
}
