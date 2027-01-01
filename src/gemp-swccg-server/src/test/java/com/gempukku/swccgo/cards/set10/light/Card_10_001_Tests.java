package com.gempukku.swccgo.cards.set10.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_10_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("combo", "10_1");
                    put("four", "1_19");
                    put("own", "1_152");
                }},
                new HashMap<>() {{
                    put("effect", "1_219");
                    put("immune", "7_233");
                    put("blaster", "12_188");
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
    public void AlterAndFriendlyFireStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("combo").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

        /** Your highest-ability character (4) tries to cancel the opponent's Effect with the given destiny. */
        private void PlayAlter(VirtualTableScenario scn, int destiny) {
            scn.MoveCardsToLSHand(scn.GetLSCard("combo"));
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("effect"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("four"), scn.GetLSFiller(1));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.PrepareLSDestiny(destiny);
            scn.LSPlayCard(scn.GetLSCard("combo"), "Draw destiny to cancel Effect");
            scn.LSChooseCard(scn.GetDSCard("effect"));
            assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSFiller(1)));
            scn.LSChooseCard(scn.GetLSCard("four"));
            scn.PassAllResponses();
            assertInZone(Zone.USED_PILE, scn.GetLSCard("combo"));
        }

    @Test
    public void AlterAndFriendlyFireCancelsEffectWhenDestinyIsLessThanAbility() {
        var scn = GetScenario();
        var effect = scn.GetDSCard("effect");

        scn.StartGame();
        PlayAlter(scn, 3);
        assertInZone(Zone.TOP_OF_LOST_PILE, effect);
    }

    @Test
    public void AlterAndFriendlyFireDoesNotCancelEffectWhenDestinyEqualsAbility() {
        var scn = GetScenario();
        var effect = scn.GetDSCard("effect");

        scn.StartGame();
        PlayAlter(scn, 4);
        assertInZone(Zone.SIDE_OF_TABLE, effect);
    }

    @Test
    public void AlterAndFriendlyFireCannotTargetEffectImmuneToAlter() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var four = scn.GetLSCard("four");
        var immune = scn.GetDSCard("immune");

        scn.StartGame();
        scn.MoveCardsToLSHand(combo);
        scn.MoveCardsToDSSideOfTable(immune);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), four);
        scn.SkipToLSTurn(Phase.CONTROL);

        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(combo));
    }

        /** Dark Side starts a battle with three characters and a blaster against your two and you draw the given destiny. */
        private void CauseAccident(VirtualTableScenario scn, int destiny) {
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLSHand(scn.GetLSCard("combo"));
            scn.MoveCardsToLocation(site, scn.GetLSCard("four"), scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
            scn.AttachCardsTo(scn.GetDSFiller(1), scn.GetDSCard("blaster"));
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSUseCardAction(site, "Initiate battle");
            scn.PassForceUseResponses();
            scn.DSPass();
            scn.PrepareLSDestiny(destiny);
            scn.LSPlayCard(scn.GetLSCard("combo"), "LOST: Make opponent's character lost");
            scn.PassAllResponses();
        }

    @Test
    public void AlterAndFriendlyFireLosesOneOpponentsCharacterOfTheirChoiceWhenDestinyIsLessThanTheirNumber() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var four = scn.GetLSCard("four");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var first = scn.GetDSFiller(1);
        var second = scn.GetDSFiller(2);
        var third = scn.GetDSFiller(3);
        CauseAccident(scn, 2);
        assertTrue(scn.DSHasCardChoicesAvailable(first, second, third));
        assertTrue(scn.DSHasCardChoiceNotAvailable(four));
        scn.DSChooseCard(second);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, second, combo);
        assertAtLocation(site, first, third, four);
    }

    @Test
    public void AlterAndFriendlyFireLosesNobodyWhenDestinyEqualsNumberOfOpponentsCharacters() {
        var scn = GetScenario();

        scn.StartGame();
        CauseAccident(scn, 3);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("combo"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void AlterAndFriendlyFireIsNotOfferedWhenOnlyYouHaveAWeapon() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var four = scn.GetLSCard("four");
        var own = scn.GetLSCard("own");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(combo);
        scn.MoveCardsToLocation(site, four, scn.GetLSFiller(1), scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.AttachCardsTo(scn.GetLSFiller(1), own);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.PassBattleStartResponses();

        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertInZone(Zone.HAND, combo);
    }

    @Test
    public void AlterAndFriendlyFireIsNotOfferedAgainstASingleArmedCharacter() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var four = scn.GetLSCard("four");
        var blaster = scn.GetDSCard("blaster");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(combo);
        scn.MoveCardsToLocation(site, four, scn.GetDSFiller(1));
        scn.AttachCardsTo(scn.GetDSFiller(1), blaster);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.PassBattleStartResponses();

        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertInZone(Zone.HAND, combo);
    }
}
