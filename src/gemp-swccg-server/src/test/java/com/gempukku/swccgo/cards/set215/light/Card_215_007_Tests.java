package com.gempukku.swccgo.cards.set215.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class Card_215_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    // The card itself is included in the Rescue the Princess objective pack
                    put("bothan", "7_5"); //spy
                }},
                new HashMap<>()
                {{
                    put("trooper", "1_194");
                    put("vader", "1_168");
                }},
                10,
                10,
                StartingSetup.RescueThePrincessVObjective,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void DetentionBlockCorridorStatsAndKeywordsAreCorrect() {
        /**
         * Title: Death Star: Detention Block Corridor (V)
         * Side: Light
         * Type: LOCATION
         * Uniqueness: UNIQUE
         * Destiny: 0
         * Icons: Special Edition, Interior Site, Mobile, Scomp Link, V Set 15
         * Dark Side Game Text: Once per game, may [download] a non-[Maintenance] Imperial trooper here.
         * Light Side Game Text: If you control with a spy, may use 2 Force to release Leia here (retrieve 1 Force).
         * Set: 15
         * Rarity: V
         */

        var scn = GetScenario();

        var card = scn.GetLSCard("corridor").getBlueprint();

        assertEquals(Title.Detention_Block_Corridor, card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.SPECIAL_EDITION);
            add(Icon.VIRTUAL_SET_15);
        }});
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("corridor"), Icon.DARK_FORCE));
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.PRISON);
        }});
    }

    @Test
    public void DetentionBlockCorridorLSCanUse2ForceToReleaseLeiaAndRetrieve1ForceIfOccupiedWithSpy() {
        var scn = GetScenario();

        var prisoner = scn.GetLSCard("prisoner");
        var bothan = scn.GetLSCard("bothan");
        var corridor = scn.GetLSCard("corridor");

        scn.StartGame();

        scn.MoveCardsToLocation(corridor, bothan);

        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1));

        scn.SkipToLSTurn(Phase.MOVE);

        assertAtLocation(corridor, bothan);
        assertTrue(prisoner.isCaptive());
        assertTrue(prisoner.isImprisoned());
        assertEquals(corridor, prisoner.getAttachedTo());
        assertEquals(7, scn.GetLSForcePileCount());
        assertEquals(0, scn.GetLSUsedPileCount());
        assertEquals(1, scn.GetLSLostPileCount());

        assertTrue(scn.LSActionAvailable("Use 2 Force to release Leia here"));
        scn.LSChooseAction("Use 2 Force to release Leia here");
        scn.PassAllResponses();

        assertAtLocation(corridor, prisoner);
        assertFalse(prisoner.isCaptive());
        assertFalse(prisoner.isImprisoned());
        assertNull(prisoner.getAttachedTo());

        assertEquals(5, scn.GetLSForcePileCount());
        //2 Force used to use the ability, and 1 retrieved from the lost pile
        assertEquals(3, scn.GetLSUsedPileCount());
        assertEquals(0, scn.GetLSLostPileCount());
    }

    @Test
    public void DetentionBlockCorridorReleaseAbilityCannotBeUsedWithoutASpy() {
        var scn = GetScenario();

        var prisoner = scn.GetLSCard("prisoner");
        var rebel = scn.GetLSFiller(1);
        var corridor = scn.GetLSCard("corridor");

        scn.StartGame();

        scn.MoveCardsToLocation(corridor, rebel);

        scn.SkipToLSTurn(Phase.MOVE);

        assertAtLocation(corridor, rebel);
        assertTrue(prisoner.isCaptive());
        assertTrue(prisoner.isImprisoned());
        assertEquals(corridor, prisoner.getAttachedTo());

        assertFalse(scn.LSActionAvailable("Use 2 Force to release Leia here"));
    }

    @Test
    public void DetentionBlockCorridorDeploysOneImperialTrooperFromReserveDeckHereOncePerGame() {
        var scn = GetScenario();
        //test1: only Imperial troopers may be chosen
        //test2: the trooper deploys here
        //test3: once per game

        var trooper = scn.GetDSCard("trooper");
        var corridor = scn.GetLSCard("corridor");

        scn.StartGame();
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(trooper, scn.GetDSCard("vader"));
        scn.DSUseCardAction(corridor, "Deploy a trooper from Reserve Deck");
        assertTrue(scn.DSHasCardChoiceAvailable(trooper));
        assertEquals(scn.GetReserveDeck(scn.DS).stream().filter(card -> card.getTitle().equals("Stormtrooper")).count(), scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertEquals(1, scn.GetCardsAtLocation(corridor).stream().filter(card -> card.getTitle().equals("Stormtrooper")).count()); //test2

        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(corridor)); //test3
    }

    @Test
    public void DetentionBlockCorridorReleaseNeedsTwoForceAndControl() {
        //test1: with 1 Force it may not be used
        //test2: with a stormtrooper there Light Side does not control it
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSCard("corridor"), scn.GetLSCard("bothan"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSActionAvailable("Use 2 Force to release Leia here"));
        scn.DrainLSForcePileTo(1);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSActionAvailable("Use 2 Force to release Leia here")); //test1

        scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSCard("corridor"), scn.GetLSCard("bothan"), scn.GetDSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSActionAvailable("Use 2 Force to release Leia here")); //test2
    }
}
