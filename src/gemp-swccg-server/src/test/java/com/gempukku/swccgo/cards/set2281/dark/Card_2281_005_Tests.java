package com.gempukku.swccgo.cards.set2281.dark;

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

import static com.gempukku.swccgo.cards.Vb89VersionAsserts.*;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Ket Maliss, Shadow Killer: original version of 1281_5 (Virtual Block 8.1 release sheet (2012-05-11)). Anything Goes only. */
public class Card_2281_005_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // ability 4
                    put("leia", "1_17"); // ability 3
                    put("abilitytwo", "1_3"); // Biggs Darklighter
                }},
                new HashMap<>() {{
                    put("ket", "2281_5");
                    put("tie", "1_304");
                    put("vader", "1_168");
                    put("system", "1_282");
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
    public void KetMalissShadowKillerStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ket").getBlueprint();

        assertEquals("Ket Maliss, Shadow Killer", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.LEGACY_BLOCK_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ASSASSIN);
        }});
    }

    private VirtualTableScenario With(String... opponents) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("ket"));
        for (String opponent : opponents)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(opponent));
        return scn;
    }

    private void CheckBonus(VirtualTableScenario scn, boolean bonus) {
        var ket = scn.GetDSCard("ket");
        assertEquals(bonus ? 5 : 4, scn.GetPower(ket));
        assertEquals(bonus ? 5 : 3, scn.game().getModifiersQuerying().getDefenseValue(scn.gameState(), ket), scn.epsilon);
    }

    @Test
    public void KetMalissShadowKillerIsPowerPlusOneAndDefenseValuePlusTwoWithOpponentsCharacterOfAbilityThree() {
        CheckBonus(With("leia"), true);
    }

    @Test
    public void KetMalissShadowKillerGetsNothingWithOpponentsCharacterOfAbilityTwo() {
        var scn = With("abilitytwo");
        assertEquals(2, scn.GetLSCard("abilitytwo").getBlueprint().getAbility(), scn.epsilon);
        CheckBonus(scn, false);
    }

    @Test
    public void KetMalissShadowKillerGetsNothingAlone() {
        CheckBonus(With(), false);
    }

    @Test
    public void KetMalissShadowKillerGetsNothingWithYourOwnCharacter() {
        var scn = With();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        CheckBonus(scn, false);
    }

    @Test
    public void KetMalissShadowKillerDrawsOneBattleDestinyIfUnableToOtherwise() {
        for (boolean withLeia : new boolean[]{true, false}) {
            var scn = With(withLeia ? "leia" : "abilitytwo");
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSInitiateBattle(scn.GetDSStartingLocation());
            scn.SkipToPowerSegment();
            assertEquals(withLeia, scn.DSDecisionAvailable("battle destiny?"));
        }
    }

    @Test
    public void KetMalissShadowKillerAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), tie);
        scn.BoardAsPilot(tie, scn.GetDSCard("ket"));
        assertEquals(tie.getBlueprint().getPower() + 2, scn.GetPower(tie), scn.epsilon);
    }

    /** Opponent's character is lost at the end of a battle at the given site. */
    private void CharacterLost(boolean sameSite) {
        var scn = With("abilitytwo");
        var site = scn.GetDSStartingLocation();
        var victim = scn.GetLSCard("abilitytwo");
        if (!sameSite)
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("ket"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        int lost = scn.GetLSLostPileCount();
        scn.LSPayBattleDamageFromCardInPlay(victim);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, victim);
        System.out.println("DBG "+sameSite+" "+scn.GetCurrentDecision().getText()+" "+scn.GetDecidingPlayer()+(scn.GetLSLostPileCount()-lost));
    }

    @Test
    public void KetMalissShadowKillerMakesOpponentLoseOneForceWhenTheirCharacterIsLostFromSameSite() {
        CharacterLost(true);
    }

    @Test
    public void KetMalissShadowKillerDoesNothingWhenTheCharacterIsLostElsewhere() {
        CharacterLost(false);
    }

    @Test
    public void KetMalissShadowKillerVersionIdentityAndText() {
        assertVersion("2281_5", "1281_5", "Ket Maliss, Shadow Killer",
                "Adds 2 to power of anything he pilots. While with opponent's character of ability > 2, Ket Maliss is power +1, defense value +2, and draws one battle destiny if unable to otherwise. Whenever an opponent's character is lost from same site, opponent loses 1 Force.",
                "", java.time.LocalDate.of(2012, 5, 11), java.time.LocalDate.of(2012, 7, 21));
        assertSameCard("2281_5", "1281_5");
    }

    @Test
    public void KetMalissShadowKillerVersionIsTheSameUniqueCardAsTheCurrentOne() {
        assertCharacterMayNotDeployWhileOtherIsOnTable("2281_5", "1281_5");
    }
}
