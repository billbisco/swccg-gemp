package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Ghoel */
public class Card_6_016_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "6_16"); // Ghoel
                    put("han", "1_11"); // Han Solo
                    put("trail", "8_75"); // Endor: Hidden Forest Trail
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("bib", "6_98"); // Bib Fortuna
                }},
                20, 20,
                StartingSetup.LSStartingLocation("8_72"), StartingSetup.DSStartingLocation("6_162"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void GhoelStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ghoel", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(0, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(Species.WOL_CABBASSHITE, card.getSpecies());
    }

    @Test
    public void GhoelDeploysOnlyAtInteriorSites() {
        var scn = GetScenario();
        var ghoel = scn.GetLSCard("card");
        scn.StartGame();
        scn.MoveCardsToLSHand(ghoel);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(ghoel);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSStartingLocation()));
    }

    @Test
    public void GhoelCannotMove() {
        var scn = GetScenario();
        var ghoel = scn.GetLSCard("card");
        var han = scn.GetLSCard("han");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("trail"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), ghoel, han);
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(han));
        assertFalse(scn.LSMoveAvailable(ghoel));
    }

    /** Ghoel and Han battle Vader (ability 6) and Tarkin (ability 3) in the Audience Chamber, on the Light Side turn. */
    private VirtualTableScenario GetBattleScenario() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"), scn.GetLSCard("han"), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassBattleStartResponses();
        return scn;
    }

    private void TargetVader(VirtualTableScenario scn) {
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
    }

    @Test
    public void GhoelTargetMayNotUseAbilityTowardBattleDestinyWhenDestinyPlusThreeExceedsAbility() {
        var scn = GetBattleScenario();
        assertEquals(6 + 3, scn.game().getModifiersQuerying().getTotalAbilityAtLocation(scn.gameState(), scn.DS, scn.GetDSStartingLocation()), VirtualTableScenario.epsilon);
        scn.PrepareLSDestiny(4); // 4 + 3 > 6
        TargetVader(scn);
        assertEquals(0, scn.GetBattleDestinyAbility(scn.GetDSCard("vader")));
        assertEquals(3, scn.GetBattleDestinyAbility(scn.GetDSCard("tarkin")));
        assertEquals(0, scn.GetDSBattleDestinyCount()); // Tarkin alone has less than 4
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"))); // once per battle
    }

    @Test
    public void GhoelTargetIsUnaffectedWhenDestinyPlusThreeEqualsAbility() {
        var scn = GetBattleScenario();
        scn.PrepareLSDestiny(3); // 3 + 3 = 6
        TargetVader(scn);
        assertEquals(6, scn.GetBattleDestinyAbility(scn.GetDSCard("vader")));
    }

    @Test
    public void GhoelTargetIsUnaffectedWhenTheDestinyDrawFails() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var bib = scn.GetDSCard("bib"); // ability 1
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"), scn.GetLSCard("han"), bib);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(scn.GetLSReserveDeckCount());
        scn.LSInitiateBattle(site);
        scn.PassBattleStartResponses();
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.LSChooseCard(bib);
        scn.PassAllResponses();
        assertEquals(1, scn.GetBattleDestinyAbility(bib));
    }

    @Test
    public void GhoelEffectLastsForTheRestOfTheTurn() {
        var scn = GetBattleScenario();
        scn.PrepareLSDestiny(4);
        TargetVader(scn);
        scn.SkipToDamageSegment(false);
        assertEquals(0, scn.GetBattleDestinyAbility(scn.GetDSCard("vader")));
    }

    @Test
    public void GhoelHasNoEffectOutsideABattleAtItsSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.BATTLE);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassBattleStartResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
