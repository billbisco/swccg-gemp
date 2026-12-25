package com.gempukku.swccgo.cards.set226.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_226_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("chewie", "109_1");
                    put("threepio", "1_5");
                }},
                new HashMap<>() {{
                    put("mara", "226_8");
                    put("saber", "110_11");
                    put("hand", "223_24");
                    put("trooper", "1_194");
                }},
                20,
                20,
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
    public void MaraJadeTheEmperorsHandStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("mara").getBlueprint();

        assertEquals("Mara Jade, The Emperor's Hand", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_26);
            add(Icon.ALIEN);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.PREMIUM);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
            add(Keyword.FEMALE);
            add(Keyword.SITH_APPRENTICE);
        }});
        assertTrue(card.hasPersona(Persona.MARA_JADE));
    }

    @Test
    public void MaraJadeTheEmperorsHandDeploysMaraJadesLightsaberHereFromReserveDeck() {
        var scn = GetScenario();
        var mara = scn.GetDSCard("mara");
        var saber = scn.GetDSCard("saber");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, mara);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(saber, trooper);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(mara, "Deploy Mara Jade's Lightsaber");
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(saber);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(mara, saber));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void MaraJadeTheEmperorsHandRetrievesCardWithMaraInGameTextWhenYouWinBattleHere() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var mara = scn.GetDSCard("mara");
        var hand = scn.GetDSCard("hand");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        //test1: only the card with Mara in game text
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, mara, rebel);
        scn.MoveCardsToTopOfDSLostPile(hand, trooper);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PassWeaponsSegmentActions();
        scn.SkipToDamageSegment(false);
        scn.DSUseCardAction(mara, "Retrieve");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(hand);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, hand);
    }

    @Test
    public void MaraJadeTheEmperorsHandImmuneToAttritionLessThanFourOrFiveIfLukeOnTable() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var mara = scn.GetDSCard("mara");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, mara);
        var modifiers = scn.game().getModifiersQuerying();
        assertEquals(4, modifiers.getImmunityToAttritionLessThan(scn.gameState(), mara), scn.epsilon);
        scn.MoveCardsToLocation(lsSite, luke);
        assertEquals(5, modifiers.getImmunityToAttritionLessThan(scn.gameState(), mara), scn.epsilon);
        assertTrue(mara.getBlueprint().isImmuneToCardTitle(Title.Rebel_Barrier));
    }

    @Test
    public void MaraJadeTheEmperorsHandPreventsBattleDestinyDrawsFromBeingAddedHere() {
        //test1: Chewie With Blaster Rifle adds one with C-3PO elsewhere; test2: not where Mara is
        assertEquals(2, BattleDestinyDraws(false)); //test1
        assertEquals(1, BattleDestinyDraws(true)); //test2
    }

    private int BattleDestinyDraws(boolean maraHere) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("chewie"), scn.GetLSCard("threepio"), scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(maraHere ? site : scn.GetLSStartingLocation(), scn.GetDSCard("mara"));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        return scn.GetLSBattleDestinyCount();
    }
}
