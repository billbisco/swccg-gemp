package com.gempukku.swccgo.cards.set1117.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1117_006_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("fallen", "1117_6");
                    put("saber", "1117_5");
                    put("saitorr", "1_64");
                    put("luke", "1_19");
                    put("leia", "1116_3");
                    put("otherLeia", "1_17");
                }},
                new HashMap<>() {{
                    put("galen", "1117_13");
                    put("bounty", "1116_47");
                    put("ig88", "109_11");
                    put("vader", "1_168");
                    put("vsaber", "1_324");
                    put("st1", "1_194");
                }},
                30, 30,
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
    public void FallenJediVStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetLSCard("fallen").getBlueprint();
        assertEquals("Fallen Jedi", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.LIGHT, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(1, bp.getDestiny(), scn.epsilon);
        assertEquals(6, bp.getPower(), scn.epsilon);
        assertEquals(6, bp.getAbility(), scn.epsilon);
        assertEquals(6, bp.getDeployCost(), scn.epsilon);
        assertEquals(7, bp.getForfeit(), scn.epsilon);
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("fallen"), Icon.WARRIOR));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_17, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.WARRIOR);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>() {{
            add(Keyword.FEMALE);
        }});
    }

    /** True if the shown card may be chosen (a Reserve Deck search shows every card, legal or not). */
    private boolean canSelect(VirtualTableScenario scn, PhysicalCardImpl card) {
        int index = scn.LSGetBPChoices().indexOf(card.getBlueprintId(true));
        return index >= 0 && Boolean.parseBoolean(scn.LSGetADParamAsList("selectable").get(index));
    }

    private static final String DEPLOY_SABER = "Deploy Elegant Lightsaber on her";

    private VirtualTableScenario fallenJediOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("fallen"));
        return scn;
    }

    @Test
    public void FallenJediVMatchingWeaponIsElegantLightsaber() {
        var scn = fallenJediOnTable();
        assertTrue(Filters.matchingWeaponForCharacter(scn.GetLSCard("fallen")).accepts(scn.game(), scn.GetLSCard("saber")));
        assertFalse(Filters.matchingWeaponForCharacter(scn.GetLSCard("luke")).accepts(scn.game(), scn.GetLSCard("saber")));
    }

    @Test
    public void FallenJediVLosesTwoForceToDeployElegantLightsaberOnHerWithSaitorrKalFasOnTable() {
        var scn = fallenJediOnTable();
        var fallen = scn.GetLSCard("fallen");
        var saber = scn.GetLSCard("saber");
        scn.AttachCardsTo(fallen, scn.GetLSCard("saitorr"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(fallen, DEPLOY_SABER);
        scn.PassAllResponses();
        int lost = scn.GetLSLostPileCount();
        for (int i = 0; i < 2; i++) {
            assertTrue(scn.AwaitingLSForceLossPayment());
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        assertEquals(lost + 2, scn.GetLSLostPileCount());
        assertTrue(canSelect(scn, saber));
        scn.LSChooseCard(saber);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(fallen, saber));
    }

    @Test
    public void FallenJediVMayNotDeployElegantLightsaberWithoutSaitorrKalFasOnTable() {
        var scn = fallenJediOnTable();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("fallen"), DEPLOY_SABER));
    }

    private int destiniesInBattle(VirtualTableScenario scn) {
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSStartingLocation());
        return Math.min(scn.GetLSBattleDestinyCount(), scn.GetLSBattleDestinyLimit());
    }

    @Test
    public void FallenJediVAddsOneBattleDestinyWithGalen() {
        var scn = fallenJediOnTable();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("galen"));
        assertEquals(2, destiniesInBattle(scn));
    }

    @Test
    public void FallenJediVAddsOneBattleDestinyWithVirtualSet16Effect() {
        var scn = fallenJediOnTable();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"), scn.GetDSCard("st1"));
        scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetDSCard("bounty"));
        assertEquals(2, destiniesInBattle(scn));
    }

    @Test
    public void FallenJediVAddsNoBattleDestinyWithoutGalenOrVirtualSet16EffectWithHer() {
        var scn = fallenJediOnTable();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("st1"));
        // The Effect is on table but at another site
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"));
        scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetDSCard("bounty"));
        assertEquals(1, destiniesInBattle(scn));
    }

    @Test
    public void FallenJediVIsImmuneToPermanentWeaponsButNotOtherWeapons() {
        var scn = fallenJediOnTable();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("otherLeia"), scn.GetDSCard("ig88"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("vsaber"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.DSUseCardAction(scn.GetDSCard("vsaber"), "Fire");
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("fallen")));
        scn.DSChooseCard(scn.GetLSCard("otherLeia"));
        scn.PrepareDSDestiny(0);
        scn.PassAllResponses();
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        scn.DSUseCardAction(scn.GetDSCard("ig88"), "Fire");
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("fallen")));
    }

    @Test
    public void FallenJediVIsImmuneToAttritionLessThanFive() {
        var scn = fallenJediOnTable();
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("fallen")), scn.epsilon);
    }
}
