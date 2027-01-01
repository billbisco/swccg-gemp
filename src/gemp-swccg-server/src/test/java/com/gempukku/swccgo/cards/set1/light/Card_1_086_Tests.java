package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_1_086_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("help", "1_86");
                    put("help2", "1_86");
                    put("obiwan", "1_21");
                    put("momaw", "1_20");
                    put("leia", "1_17");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("jundland", "1_293");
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
    public void HelpMeObiWanKenobiStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("help").getBlueprint();

        assertEquals("Help Me Obi-Wan Kenobi", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.HOLOGRAM);
        }});
    }

    private static final String APPLY_ABILITY = "Apply Obi-Wan's ability";
    private static final String REACT = "Move Rebel";

    /** Obi-Wan is at Marketplace; a Rebel Trooper and a Stormtrooper battle at Chasm Walkway. */
    private VirtualTableScenario battleElsewhere(boolean opponentAtObiWansSite) {
        var scn = GetScenario();
        scn.MoveCardsToLSHand(scn.GetLSCard("help"), scn.GetLSCard("help2"));
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"));
        if (opponentAtObiWansSite) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(2));
        }
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSFiller(1), scn.GetDSFiller(1));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSStartingLocation());
        scn.PassBattleStartResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        return scn;
    }

    private void applyAbility(VirtualTableScenario scn, PhysicalCardImpl help, int amount) {
        scn.LSPlayCard(help, APPLY_ABILITY);
        scn.LSDecided(amount);
        scn.PassAllResponses();
    }

    @Test
    public void HelpMeObiWanKenobiAppliesChosenAbilityToBattleDestinyAtAnotherLocation() {
        var scn = battleElsewhere(false);
        applyAbility(scn, scn.GetLSCard("help"), 3);
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("help"));
        scn.PassWeaponsSegmentActions();
        scn.PrepareLSDestiny(5);
        scn.SkipBattleDestinyDraws(true);
        assertEquals(5, scn.GetLSTotalDestiny());
    }

    @Test
    public void HelpMeObiWanKenobiAppliesOnlyTheAmountChosen() {
        var scn = battleElsewhere(false);
        applyAbility(scn, scn.GetLSCard("help"), 2);
        scn.PassWeaponsSegmentActions();
        scn.SkipBattleDestinyDraws(true);
        assertEquals(0, scn.GetLSTotalDestiny());
    }

    @Test
    public void HelpMeObiWanKenobiAbilityUsedMayNotBeUsedAgainThatTurn() {
        var scn = battleElsewhere(false);
        var obiwan = scn.GetLSCard("obiwan");
        assertEquals(6, scn.GetBattleDestinyAbility(obiwan));
        scn.LSPlayCard(scn.GetLSCard("help"), APPLY_ABILITY);
        assertEquals("6", scn.LSGetFirstADParam("max"));
        scn.LSDecided(4);
        scn.PassAllResponses();
        assertEquals(2, scn.GetBattleDestinyAbility(obiwan));

        scn.DSPass();
        scn.LSPlayCard(scn.GetLSCard("help2"), APPLY_ABILITY);
        assertEquals("2", scn.LSGetFirstADParam("max"));
        scn.LSDecided(2);
        scn.PassAllResponses();
        assertEquals(0, scn.GetBattleDestinyAbility(obiwan));

        scn.PassWeaponsSegmentActions();
        scn.SkipBattleDestinyDraws(false);
        scn.PassResponses("INITIAL_ATTRITION_CALCULATED");
        scn.PassDamageSegmentActions();
        scn.PassAllResponses();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertEquals(6, scn.GetBattleDestinyAbility(obiwan));
    }

    @Test
    public void HelpMeObiWanKenobiAbilityAppliedByTwoCopiesDoesNotAddTogether() {
        var scn = battleElsewhere(false);
        applyAbility(scn, scn.GetLSCard("help"), 2);
        scn.DSPass();
        applyAbility(scn, scn.GetLSCard("help2"), 1);
        assertEquals(3, scn.GetBattleDestinyAbility(scn.GetLSCard("obiwan")));
        scn.PassWeaponsSegmentActions();
        scn.SkipBattleDestinyDraws(true);
        assertEquals(0, scn.GetLSTotalDestiny());
    }

    @Test
    public void HelpMeObiWanKenobiRequiresObiWansSiteToBeControlled() {
        var scn = battleElsewhere(true);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("help"), APPLY_ABILITY));
    }

    @Test
    public void HelpMeObiWanKenobiMayNotApplyAbilityOfObiWanInTheBattle() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLSHand(scn.GetLSCard("help"));
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"), scn.GetDSFiller(1));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassBattleStartResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("help")));
    }

    /** Light Side characters at Jundland Wastes, next to a battle at Marketplace. */
    private VirtualTableScenario charactersNextToBattleSite() {
        var scn = GetScenario();
        var jundland = scn.GetDSCard("jundland");
        scn.MoveCardsToLSHand(scn.GetLSCard("help"));
        scn.StartGame();
        scn.MoveLocationToTable(jundland);
        assertTrue(scn.IsAdjacentTo(jundland, scn.GetDSStartingLocation()));
        scn.MoveCardsToLocation(jundland, scn.GetLSCard("luke"), scn.GetLSCard("momaw"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSFiller(1), scn.GetDSFiller(1));
        scn.LSActivateForceCheat(2);
        return scn;
    }

    @Test
    public void HelpMeObiWanKenobiMovesOneRebelAsReactToAdjacentBattleSite() {
        var scn = charactersNextToBattleSite();
        var site = scn.GetDSStartingLocation();
        var luke = scn.GetLSCard("luke");
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.LSPlayCard(scn.GetLSCard("help"), REACT);
        assertTrue(scn.LSHasCardChoiceAvailable(luke));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("momaw"), scn.GetLSCard("leia")));
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertAtLocation(site, luke);
        assertTrue(scn.IsParticipatingInBattle(luke));
        assertAtLocation(scn.GetDSCard("jundland"), scn.GetLSCard("momaw"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("help"));
    }

    @Test
    public void HelpMeObiWanKenobiMayNotReactToYourOwnBattle() {
        var scn = charactersNextToBattleSite();
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("help")));
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("help")));
    }
}
