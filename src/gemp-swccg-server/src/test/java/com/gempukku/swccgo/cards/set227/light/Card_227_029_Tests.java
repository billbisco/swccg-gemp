package com.gempukku.swccgo.cards.set227.light;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_227_029_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("quigon", "227_29");
                    put("slave", "221_46");
                    put("padawan", "200_2");
                    put("rebel", "1_28");
                    put("hut", "217_47");
                    put("junkyard", "12_87");
                    put("mace", "12_13");
                }},
                new HashMap<>()
                {{
                    put("strike", "5_135");
                    put("maulstrikes", "12_153");
                    put("maul", "11_54");
                    put("trooper", "1_194");
                    put("rifle", "1_312");
                    put("vader", "1_168");
                    put("saber", "1_324");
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
    public void QuiGonJinnStatsAndKeywordsAreCorrect() {
        /**
         * Title: Qui-Gon Jinn
         * Side: Light
         * Type: Character
         * Subtype: Jedi Master
         * Uniqueness: Unique
         * Destiny: 1
         * Deploy: 7
         * Power: 6
         * Ability: 7
         * Forfeit: 9
         * Icons: Warrior
         * Lore: Accepted Obi-Wan Kenobi as his Padawan learner. Was given orders to protect Queen Amidala at all costs.
         * Game Text: Where present, [Tatooine] Anakin deploys -2 and, while with Qui-Gon, may not be targeted by
         *              weapons and adds one [Dark Side] icon and one [Light Side] icon here. Once per game, may
         *              stack top card of Lost Pile on your Podracer. Immune to Dark Strike, Maul Strikes, and
         *              attrition.
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("quigon").getBlueprint();

        assertEquals("Qui-Gon Jinn", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        assertEquals(CardCategory.CHARACTER, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WARRIOR);
            add(Icon.JEDI_MASTER);
            add(Icon.VIRTUAL_SET_27);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.QUIGON);
        }});
    }

    @Test
    public void QuiGonJinnMakesTatooineAnakinDeployForTwoLessWherePresent() {
        var scn = GetScenario();

        var quigon = scn.GetLSCard("quigon");
        var slave = scn.GetLSCard("slave");
        var junkyard = scn.GetLSCard("junkyard");

        scn.StartGame();

        scn.MoveLocationToTable(junkyard);
        scn.MoveCardsToLocation(junkyard, quigon);
        scn.MoveCardsToLSHand(slave);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(slave);
        scn.LSChooseCard(junkyard);
        scn.PassAllResponses();
        assertAtLocation(junkyard, slave);
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void QuiGonJinnDoesNotMakeTatooineAnakinDeployForLessElsewhere() {
        var scn = GetScenario();

        var quigon = scn.GetLSCard("quigon");
        var slave = scn.GetLSCard("slave");
        var junkyard = scn.GetLSCard("junkyard");
        var hut = scn.GetLSCard("hut");

        scn.StartGame();

        scn.MoveLocationToTable(junkyard);
        scn.MoveLocationToTable(hut);
        scn.MoveCardsToLocation(junkyard, quigon);
        scn.MoveCardsToLSHand(slave);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(slave);
        scn.LSChooseCard(hut);
        scn.PassAllResponses();
        assertAtLocation(hut, slave);
        assertEquals(force - 4, scn.GetLSForcePileCount());
    }

    @Test
    public void QuiGonJinnAddsForceIconsHereWhileWithTatooineAnakin() {
        var scn = GetScenario();

        var quigon = scn.GetLSCard("quigon");
        var slave = scn.GetLSCard("slave");
        var padawan = scn.GetLSCard("padawan");
        var junkyard = scn.GetLSCard("junkyard");
        var hut = scn.GetLSCard("hut");

        scn.StartGame();

        scn.MoveLocationToTable(junkyard);
        scn.MoveLocationToTable(hut);
        scn.MoveCardsToLocation(junkyard, quigon, padawan);
        scn.MoveCardsToLocation(hut, slave);
        //test1: another Anakin, or not with Qui-Gon
        assertEquals(1, scn.GetIconCount(junkyard, Icon.LIGHT_FORCE));
        assertEquals(1, scn.GetIconCount(junkyard, Icon.DARK_FORCE));
        assertEquals(0, scn.GetIconCount(hut, Icon.DARK_FORCE));
        //test2: with Qui-Gon
        scn.MoveCardsToLSHand(padawan);
        scn.MoveCardsToLocation(junkyard, slave);
        assertEquals(2, scn.GetIconCount(junkyard, Icon.LIGHT_FORCE));
        assertEquals(2, scn.GetIconCount(junkyard, Icon.DARK_FORCE));
        assertEquals(0, scn.GetIconCount(hut, Icon.DARK_FORCE));
    }

    @Test
    public void QuiGonJinnProtectsTatooineAnakinFromWeapons() {
        var scn = GetScenario();

        var quigon = scn.GetLSCard("quigon");
        var slave = scn.GetLSCard("slave");
        var rebel = scn.GetLSCard("rebel");
        var junkyard = scn.GetLSCard("junkyard");
        var trooper = scn.GetDSCard("trooper");
        var rifle = scn.GetDSCard("rifle");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();

        scn.MoveLocationToTable(junkyard);
        scn.MoveCardsToLocation(junkyard, quigon, slave, rebel, trooper, vader);
        scn.AttachCardsTo(trooper, rifle);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(junkyard);
        scn.PassAllResponses();
        scn.DSUseCardAction(rifle);
        assertTrue(scn.DSHasCardChoicesAvailable(quigon, rebel));
        assertFalse(scn.DSHasCardChoiceAvailable(slave));
    }

    @Test
    public void QuiGonJinnDoesNotProtectTatooineAnakinWithoutQuiGon() {
        var scn = GetScenario();

        var slave = scn.GetLSCard("slave");
        var rebel = scn.GetLSCard("rebel");
        var junkyard = scn.GetLSCard("junkyard");
        var trooper = scn.GetDSCard("trooper");
        var rifle = scn.GetDSCard("rifle");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();

        scn.MoveLocationToTable(junkyard);
        scn.MoveCardsToLocation(junkyard, slave, rebel, trooper, vader);
        scn.AttachCardsTo(trooper, rifle);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(junkyard);
        scn.PassAllResponses();
        scn.DSUseCardAction(rifle);
        assertTrue(scn.DSHasCardChoicesAvailable(slave, rebel));
    }

    @Test
    public void QuiGonJinnIsImmuneToAttrition() {
        var scn = GetScenario();

        var quigon = scn.GetLSCard("quigon");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetDSCard("starting-location"), quigon);
        assertEquals(Float.MAX_VALUE, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), quigon), scn.epsilon);
    }

    @Test
    public void QuiGonJinnIsImmuneToMaulStrikes() {
        var scn = GetScenario();

        var quigon = scn.GetLSCard("quigon");
        var mace = scn.GetLSCard("mace");
        var maul = scn.GetDSCard("maul");
        var maulstrikes = scn.GetDSCard("maulstrikes");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, quigon, maul);
        scn.MoveCardsToDSHand(maulstrikes);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        //only the option to take a lightsaber into hand could be left
        assertFalse(scn.DSCardPlayAvailable(maulstrikes, "Initiate duel"));
        //another Jedi may be targeted
        scn.MoveCardsToLocation(marketplace, mace);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(maulstrikes, "Initiate duel"));
    }

    @Test
    public void QuiGonJinnIsImmuneToDarkStrike() {
        var scn = GetScenario();

        var quigon = scn.GetLSCard("quigon");
        var rebel = scn.GetLSCard("rebel");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        var strike = scn.GetDSCard("strike");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, quigon, vader);
        scn.AttachCardsTo(vader, saber);
        scn.MoveCardsToDSHand(strike);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        scn.DSUseCardAction(saber);
        scn.DSChooseCard(quigon);
        scn.PassForceUseResponses();
        scn.PrepareDSDestiny(5);
        scn.PrepareDSDestiny(5);
        scn.PassResponses("Fire ");
        scn.PassDestinyDrawResponses();
        scn.PassDestinyDrawResponses();
        scn.PassResponses("ABOUT_TO_BE_HIT");
        scn.PassResponses("HIT -");
        scn.PassResponses("FORFEIT_REDUCED");
        assertTrue(quigon.isHit());
        //Dark Strike could place a just hit character in Lost Pile
        PassAllResponsesNeverOffering(scn, strike);
        //Dark Strike could have placed a just hit character in Lost Pile
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertInHand(strike);
        assertAtLocation(marketplace, quigon);
    }

    /** Passes every optional response and checks that none of them offered the given card. */
    private void PassAllResponsesNeverOffering(VirtualTableScenario scn, PhysicalCardImpl card) {
        while (scn.GetCurrentDecision().getText().toLowerCase().contains("optional response")) {
            var offered = scn.GetADParamAsList(scn.GetDecidingPlayer(), "cardId");
            assertFalse(offered != null && offered.contains(String.valueOf(card.getCardId())));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
