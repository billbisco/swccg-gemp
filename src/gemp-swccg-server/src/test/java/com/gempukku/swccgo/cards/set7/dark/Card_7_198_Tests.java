package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_198_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("figrin", "1_9");
                    put("artoo", "2_14");
                }},
                new HashMap<>() {{
                    put("rapper", "7_198");
                    put("lirin", "2_94");
                    put("vader", "1_168");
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
    public void RappertunieStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rapper").getBlueprint();

        assertEquals("Rappertunie", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.SHAWDA_UBB, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MUSICIAN);
        }});
    }

    /** Light Side initiates battle at the Marketplace; returns the Force used. */
    private int ForceUsedByOpponentToInitiateBattle(VirtualTableScenario scn) {
        var dsLocation = scn.GetDSStartingLocation();
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.BATTLE);
        int force = scn.GetLSForcePileCount();
        scn.LSInitiateBattle(dsLocation);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void RappertunieOpponentMustUseOneMoreForceToInitiateBattleForEachMusicianPresent() {
        var scn = GetScenario();
        //three musicians present, himself and opponent's included: 1 + 3
        var luke = scn.GetLSCard("luke");
        var figrin = scn.GetLSCard("figrin");
        var rapper = scn.GetDSCard("rapper");
        var lirin = scn.GetDSCard("lirin");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, rapper, lirin, figrin, luke, vader);
        assertEquals(1 + 3, ForceUsedByOpponentToInitiateBattle(scn));
    }

    @Test
    public void RappertunieDoesNotAddToForceToInitiateBattleElsewhere() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var rapper = scn.GetDSCard("rapper");
        var lirin = scn.GetDSCard("lirin");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        var lsLocation = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(lsLocation, rapper, lirin);
        scn.MoveCardsToLocation(dsLocation, luke, vader);
        assertEquals(1, ForceUsedByOpponentToInitiateBattle(scn));
    }

    @Test
    public void RappertunieDoesNotAddToForceYouUseToInitiateBattle() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var rapper = scn.GetDSCard("rapper");
        var lirin = scn.GetDSCard("lirin");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, rapper, lirin, luke);
        scn.SkipToPhase(Phase.BATTLE);
        int force = scn.GetDSForcePileCount();
        scn.DSInitiateBattle(dsLocation);
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    /** In battle he targets Luke (defense value 4) with the destiny. */
    private void TargetLuke(VirtualTableScenario scn, int destiny) {
        var luke = scn.GetLSCard("luke");
        var artoo = scn.GetLSCard("artoo");
        var rapper = scn.GetDSCard("rapper");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, rapper, luke, artoo);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsLocation);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(rapper);
        assertTrue(scn.DSHasCardChoiceAvailable(luke));
        assertFalse(scn.DSHasCardChoiceAvailable(artoo));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
    }

    @Test
    public void RappertunieMayResetPowerOfNonDroidCharacterToZeroThisBattle() {
        var scn = GetScenario();
        //test1: destiny 5 > 4: power 0
        //test2: until the end of the battle
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        TargetLuke(scn, 5);
        assertEquals(4, scn.GetDefense(luke));
        assertEquals(0, scn.GetPower(luke)); //test1
        scn.SkipToDamageSegment();
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        scn.PassDamageSegmentActions();
        assertFalse(scn.IsActiveBattle());
        assertEquals(3, scn.GetPower(luke)); //test2
    }

    @Test
    public void RappertunieDoesNotResetPowerIfDestinyEqualsDefenseValue() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        TargetLuke(scn, 4);
        assertEquals(3, scn.GetPower(luke));
    }

    @Test
    public void RappertunieMayTargetYourOwnNonDroidCharacterToo() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var rapper = scn.GetDSCard("rapper");
        var lirin = scn.GetDSCard("lirin");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, rapper, lirin, luke);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsLocation);
        scn.PassAllResponses();
        scn.DSUseCardAction(rapper);
        assertTrue(scn.DSHasCardChoicesAvailable(luke, lirin));
    }
}
