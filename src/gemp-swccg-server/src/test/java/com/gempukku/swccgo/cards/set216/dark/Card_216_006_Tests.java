package com.gempukku.swccgo.cards.set216.dark;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_216_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("padme", "203_10");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("chewie", "2_3");
                    put("leia", "1_17");
                    put("kenobi", "1_21");
                    put("oldpadme", "14_1");
                }},
                new HashMap<>()
                {{
                    put("vader", "216_6");
                    put("saber", "1_324");
                    put("tie", "1_304");
                    put("coruscant", "12_165");
                    put("square", "7_278");
                    put("sniper", "10_47");
                    put("lyrsa", "1_194");
                    put("cruiser", "1_300");
                    put("trooper", "1_194");
                    put("bespin", "5_164");
                    put("other", "11_52");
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
    public void DarthVaderBetrayerOfTheJediStatsAndKeywordsAreCorrect() {
        /**
         * Title: Darth Vader, Betrayer Of The Jedi
         * Side: Dark
         * Type: Character
         * Subtype: Sith
         * Uniqueness: Unique
         * Destiny: 1
         * Deploy: 6
         * Power: 6
         * Ability: 6
         * Forfeit: 8
         * Icons: Pilot Warrior
         * Lore: Leader.
         * Game Text: [Pilot] 3. During battle, if a lightsaber swung by Vader just ‘hit’ a character, character’s
         *              game text is canceled (and if Amidala, she is immediately lost). While on Coruscant, adds one
         *              [Dark Side] icon here. Immune to [Set 3] Amidala and attrition < 5.
         */
        var scn = GetScenario();

        var card = scn.GetDSCard("vader").getBlueprint();

        assertEquals("Darth Vader, Betrayer Of The Jedi", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertEquals(CardCategory.CHARACTER, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.SITH);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
            add(Icon.SITH);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.VADER);
        }});
    }

    @Test
    public void DarthVaderBetrayerOfTheJediAddsThreeToPowerOfAnythingHePilots() {
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var cruiser = scn.GetDSCard("cruiser");
        var bespin = scn.GetDSCard("bespin");

        scn.StartGame();

        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToLocation(bespin, cruiser);
        scn.BoardAsPilot(cruiser, vader);
        //Black 3 is power 1
        assertEquals(4, scn.GetPower(cruiser));
    }

    @Test
    public void DarthVaderBetrayerOfTheJediAddsDarkSideIconOnlyHereWhileOnCoruscant() {
        var scn = GetScenario();

        var vader = scn.GetDSCard("vader");
        var coruscant = scn.GetDSCard("coruscant");
        var square = scn.GetDSCard("square");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveLocationToTable(coruscant);
        scn.MoveLocationToTable(square);
        int atSquare = scn.GetIconCount(square, Icon.DARK_FORCE);
        int atMarketplace = scn.GetIconCount(marketplace, Icon.DARK_FORCE);
        scn.MoveCardsToLocation(marketplace, vader);
        assertEquals(atMarketplace, scn.GetIconCount(marketplace, Icon.DARK_FORCE));
        scn.MoveCardsToLocation(square, vader);
        assertEquals(atSquare + 1, scn.GetIconCount(square, Icon.DARK_FORCE));
        assertEquals(atMarketplace, scn.GetIconCount(marketplace, Icon.DARK_FORCE));
    }

    @Test
    public void DarthVaderBetrayerOfTheJediIsImmuneToAttritionLessThanFiveAndToPadmeNaberrie() {
        var scn = GetScenario();

        var padme = scn.GetLSCard("padme");
        var vader = scn.GetDSCard("vader");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, vader, padme);
        scn.DSActivateForceCheat(1);
        assertFalse(vader.isGameTextCanceled());
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), vader), scn.epsilon);
    }

    @Test
    public void DarthVaderBetrayerOfTheJediCancelsGameTextOfCharacterHitByHisLightsaberDuringBattle() {
        var scn = GetScenario();

        var chewie = scn.GetLSCard("chewie");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        HitWithLightsaber(scn, chewie);
        assertTrue(chewie.isHit());
        assertTrue(chewie.isGameTextCanceled());
        assertAtLocation(marketplace, chewie);
    }

    @Test
    public void DarthVaderBetrayerOfTheJediDoesNotCancelGameTextOfCharacterHitOutsideBattle() {
        var scn = GetScenario();

        var chewie = scn.GetLSCard("chewie");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        var sniper = scn.GetDSCard("sniper");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, vader, chewie);
        scn.AttachCardsTo(vader, saber);
        scn.MoveCardsToDSHand(sniper);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(sniper);
        scn.DSChooseCard(saber);
        scn.PrepareDSDestiny(5);
        scn.PrepareDSDestiny(5);
        scn.PassAllResponses();
        //only the Interrupt responds: the hit character is lost
        assertFalse(scn.DSDecisionAvailable("Required responses"));
        assertInZone(Zone.TOP_OF_LOST_PILE, chewie);
    }

    @Test
    public void DarthVaderBetrayerOfTheJediLosesAmidalaHitByHisLightsaberDuringBattle() {
        var scn = GetScenario();

        var padme = scn.GetLSCard("padme");

        scn.StartGame();

        HitWithLightsaber(scn, padme);
        assertInZone(Zone.TOP_OF_LOST_PILE, padme);
    }

    private void HitWithLightsaber(VirtualTableScenario scn, PhysicalCardImpl target) {
    var marketplace = scn.GetDSCard("starting-location");
    var vader = scn.GetDSCard("vader");
    var saber = scn.GetDSCard("saber");
    scn.MoveCardsToLocation(marketplace, vader, target);
    scn.AttachCardsTo(vader, saber);
    scn.DSActivateForceCheat(4);
    scn.SkipToPhase(Phase.BATTLE);
    scn.DSInitiateBattle(marketplace);
    scn.PassAllResponses();
    scn.DSUseCardAction(saber);
    scn.DSChooseCard(target);
    scn.PrepareDSDestiny(5);
    scn.PrepareDSDestiny(5);
    scn.PassResponses("Fire ");
    scn.PassDestinyDrawResponses();
    scn.PassDestinyDrawResponses();
    scn.PassAllResponses();
    }
}
