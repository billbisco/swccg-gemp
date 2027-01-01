package com.gempukku.swccgo.cards.set10.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_10_030_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("effect", "9_32");
                    put("immune", "9_43");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("combo", "10_30");
                    put("four", "1_171");
                    put("own", "12_188");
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
    public void AlterAndCollateralDamageStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("combo").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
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
            scn.MoveCardsToDSHand(scn.GetDSCard("combo"));
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("effect"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("four"), scn.GetDSFiller(1));
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.PrepareDSDestiny(destiny);
            scn.DSPlayCard(scn.GetDSCard("combo"), "Draw destiny to cancel Effect");
            scn.DSChooseCard(scn.GetLSCard("effect"));
            assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSFiller(1)));
            scn.DSChooseCard(scn.GetDSCard("four"));
            scn.PassAllResponses();
            assertInZone(Zone.USED_PILE, scn.GetDSCard("combo"));
        }

    @Test
    public void AlterAndCollateralDamageCancelsEffectWhenDestinyIsLessThanAbility() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");

        scn.StartGame();
        PlayAlter(scn, 3);
        assertInZone(Zone.TOP_OF_LOST_PILE, effect);
    }

    @Test
    public void AlterAndCollateralDamageDoesNotCancelEffectWhenDestinyEqualsAbility() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");

        scn.StartGame();
        PlayAlter(scn, 4);
        assertInZone(Zone.SIDE_OF_TABLE, effect);
    }

    @Test
    public void AlterAndCollateralDamageCannotTargetEffectImmuneToAlter() {
        var scn = GetScenario();
        var combo = scn.GetDSCard("combo");
        var four = scn.GetDSCard("four");
        var immune = scn.GetLSCard("immune");

        scn.StartGame();
        scn.MoveCardsToDSHand(combo);
        scn.MoveCardsToLSSideOfTable(immune);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), four);
        scn.SkipToDSTurn(Phase.CONTROL);

        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(combo));
    }

        /** Light Side starts a battle with three characters and a blaster against your two and you draw the given destiny. */
        private void CauseAccident(VirtualTableScenario scn, int destiny) {
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToDSHand(scn.GetDSCard("combo"));
            scn.MoveCardsToLocation(site, scn.GetDSCard("four"), scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
            scn.AttachCardsTo(scn.GetLSFiller(1), scn.GetLSCard("blaster"));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSUseCardAction(site, "Initiate battle");
            scn.PassForceUseResponses();
            scn.LSPass();
            scn.PrepareDSDestiny(destiny);
            scn.DSPlayCard(scn.GetDSCard("combo"), "LOST: Make opponent's character lost");
            scn.PassAllResponses();
        }

    @Test
    public void AlterAndCollateralDamageLosesOneOpponentsCharacterOfTheirChoiceWhenDestinyIsLessThanTheirNumber() {
        var scn = GetScenario();
        var combo = scn.GetDSCard("combo");
        var four = scn.GetDSCard("four");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var first = scn.GetLSFiller(1);
        var second = scn.GetLSFiller(2);
        var third = scn.GetLSFiller(3);
        CauseAccident(scn, 2);
        assertTrue(scn.LSHasCardChoicesAvailable(first, second, third));
        assertTrue(scn.LSHasCardChoiceNotAvailable(four));
        scn.LSChooseCard(second);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, second, combo);
        assertAtLocation(site, first, third, four);
    }

    @Test
    public void AlterAndCollateralDamageLosesNobodyWhenDestinyEqualsNumberOfOpponentsCharacters() {
        var scn = GetScenario();

        scn.StartGame();
        CauseAccident(scn, 3);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("combo"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void AlterAndCollateralDamageIsNotOfferedWhenOnlyYouHaveAWeapon() {
        var scn = GetScenario();
        var combo = scn.GetDSCard("combo");
        var four = scn.GetDSCard("four");
        var own = scn.GetDSCard("own");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(combo);
        scn.MoveCardsToLocation(site, four, scn.GetDSFiller(1), scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.AttachCardsTo(scn.GetDSFiller(1), own);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.PassBattleStartResponses();

        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertInZone(Zone.HAND, combo);
    }

    @Test
    public void AlterAndCollateralDamageIsNotOfferedAgainstASingleArmedCharacter() {
        var scn = GetScenario();
        var combo = scn.GetDSCard("combo");
        var four = scn.GetDSCard("four");
        var blaster = scn.GetLSCard("blaster");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(combo);
        scn.MoveCardsToLocation(site, four, scn.GetLSFiller(1));
        scn.AttachCardsTo(scn.GetLSFiller(1), blaster);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.PassBattleStartResponses();

        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertInZone(Zone.HAND, combo);
    }
}
