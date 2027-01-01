package com.gempukku.swccgo.cards.set2240.dark;

import com.gempukku.swccgo.cards.LegacyVersionAsserts;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original Galen Marek, Starkiller (Dec 2009 sheet, printed as Galen, Secret Apprentice), a version of 1240_8. */
public class Card_2240_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("fallenJedi", "1117_6");
                    put("luke", "1_19");
                    put("obiwan", "1_21");
                    put("saber", "1_157");
                    put("clash", "5_38");
                    put("letsGoLeft", "14_2");
                }},
                new HashMap<>() {{
                    put("galen", "2240_8");
                    put("blackLeader", "1117_12");
                    put("trooper", "1_194");
                    put("lightning", "9_136");
                    put("fighter", "1117_14");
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
    public void GalenSecretApprenticeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("galen").getBlueprint();
        assertEquals("Galen Marek, Starkiller", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals("'Perhaps you are not as strong as the Emperor thought.'", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.SITH);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.GALEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.SITH);
            add(Icon.WARRIOR);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void GalenSecretApprenticeForfeitMayNotBeReduced() {
        //test1: another passenger's forfeit is reduced by 4 by Let's Go Left
        //test2: Galen's is not
        var scn = GetScenario();
        var fighter = scn.GetDSCard("fighter");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), fighter);
        scn.BoardAsPassenger(fighter, scn.GetDSCard("galen"), scn.GetDSCard("trooper"));
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("trooper")));
        assertEquals(7, scn.GetForfeit(scn.GetDSCard("galen")));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("letsGoLeft"));
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("trooper"))); //test1
        assertEquals(7, scn.GetForfeit(scn.GetDSCard("galen"))); //test2
    }

    @Test
    public void GalenSecretApprenticeIsPowerAndDefenseValuePlusTwoOnlyWhileWithFallenJedi() {
        var scn = GetScenario();
        var galen = scn.GetDSCard("galen");
        var fallenJedi = scn.GetLSCard("fallenJedi");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), galen, scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), fallenJedi);
        assertEquals(6, scn.GetPower(galen));
        assertEquals(5, scn.GetDefense(galen));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), fallenJedi);
        assertEquals(8, scn.GetPower(galen));
        assertEquals(7, scn.GetDefense(galen));
    }

    private boolean ForceLightningPlayable(boolean defending, String companion) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("galen"), scn.GetLSCard("luke"));
        if (companion != null) scn.MoveCardsToLocation(site, scn.GetDSCard(companion));
        scn.MoveCardsToDSHand(scn.GetDSCard("lightning"));
        scn.EnsureDSForcePile(3);
        scn.EnsureLSForcePile(3);
        scn.StartBattleAndSkipToWeaponsSegment(defending ? scn.LS : scn.DS, site);
        if (defending) scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        return scn.DSCardPlayAvailable(scn.GetDSCard("lightning"), "Make target lost");
    }

    @Test
    public void GalenSecretApprenticeMayBeTargetedByForceLightningWhileDefendingAlone() {
        assertTrue(ForceLightningPlayable(true, null));
    }

    @Test
    public void GalenSecretApprenticeMayBeTargetedByForceLightningWhileDefendingWithBlackLeader() {
        assertTrue(ForceLightningPlayable(true, "blackLeader"));
    }

    @Test
    public void GalenSecretApprenticeMayNotBeTargetedByForceLightningWhileDefendingWithAnotherCharacter() {
        assertFalse(ForceLightningPlayable(true, "trooper"));
    }

    @Test
    public void GalenSecretApprenticeMayNotBeTargetedByForceLightningWhenHeInitiatedTheBattle() {
        assertFalse(ForceLightningPlayable(false, null));
    }

    @Test
    public void GalenSecretApprenticeIsImmuneToClashOfSabers() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("galen"), scn.GetDSCard("trooper"), scn.GetLSCard("obiwan"));
        scn.AttachCardsTo(scn.GetLSCard("obiwan"), scn.GetLSCard("saber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("clash"));
        scn.EnsureLSForcePile(2);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("clash"), "Prevent character");
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("trooper")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("galen")));
    }

    @Test
    public void GalenSecretApprenticeIsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("galen"));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("galen")), scn.epsilon);
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("galen", "2240_8");
                    put("current", "1240_8");
                }},
                10, 10,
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
    public void GalenMarekStarkillerGalenIsTheSameCardWithTheOldText() {
        var scn = GetVersionScenario();
        LegacyVersionAsserts.assertVersionOf(scn.GetDSCard("current").getBlueprint(), scn.GetDSCard("galen").getBlueprint(),
                "Galen's forfeit may not be reduced. Power and defense value +2 while with Fallen Jedi. If defending a battle alone (or defending with Black Leader), may be targeted by Force Lightning. Immune to Clash Of Sabers and attrition < 4.",
                "1240_8", "", LocalDate.of(2009, 12, 7), LocalDate.of(2013, 4, 27));
    }

    @Test
    public void GalenMarekStarkillerGalenIsTheSameUniqueCardAsTheCurrentVersion() {
        for (boolean currentOnTable : java.util.List.of(true, false)) {
            for (boolean otherOut : java.util.List.of(false, true)) {
                var scn = GetVersionScenario();
                var onTable = scn.GetDSCard(currentOnTable ? "current" : "galen");
                var inHand = scn.GetDSCard(currentOnTable ? "galen" : "current");
                scn.StartGame();
                if (otherOut)
                    scn.MoveCardsToLocation(scn.GetDSStartingLocation(), onTable);
                scn.MoveCardsToDSHand(inHand);
                scn.SkipToDSTurn(Phase.DEPLOY);
                scn.EnsureDSForcePile(8);
                assertEquals(!otherOut, scn.DSDeployAvailable(inHand));
            }
        }
    }
}
