package com.gempukku.swccgo.cards.set2250.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.cards.LegacyVersionAssertions.assertLegacyVersion;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static com.gempukku.swccgo.cards.LegacyVersionAssertions.assertLegacyVersion;
import static org.junit.Assert.assertTrue;

/** Mace Windu (V) original version of 1250_45. */
public class Card_2250_045_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mace", "2250_45");
                    put("saber", "1_155"); // Jedi Lightsaber
                    put("senate", "12_75");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("fett", "1261_4"); // adds one battle destiny if with your alien or Imperial
                    put("trooper", "1_194");
                    put("trooper2", "1_195");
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
    public void MaceWinduStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("mace").getBlueprint();

        assertEquals("Mace Windu", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.JEDI_MASTER);
            add(Icon.WARRIOR);
            add(Icon.LEGACY_BLOCK_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JEDI_COUNCIL_MEMBER);
        }});
    }

    @Test
    public void MaceWindusGameTextMayNotBeCanceledExceptAtSenate() {
        var scn = GetScenario();
        var mace = scn.GetLSCard("mace");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("senate"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), mace);
        assertTrue(scn.game().getModifiersQuerying().isProhibitedFromHavingGameTextCanceled(scn.gameState(), mace));
        scn.MoveCardsToLocation(scn.GetLSCard("senate"), mace);
        assertFalse(scn.game().getModifiersQuerying().isProhibitedFromHavingGameTextCanceled(scn.gameState(), mace));
    }

    @Test
    public void MaceWinduMayFireOneWeaponTwiceDuringBattle() {
        var scn = GetScenario();
        var saber = scn.GetLSCard("saber");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("mace"), scn.GetDSCard("trooper"), scn.GetDSCard("trooper2"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("mace"), saber);
        scn.LSActivateForceCheat(6);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        for (String target : new String[]{"trooper", "trooper2"}) {
            scn.PrepareLSDestiny(6);
            scn.LSUseCardAction(saber, "Fire");
            scn.LSChooseCard(scn.GetDSCard(target));
            scn.PassAllResponses();
            assertTrue(scn.GetDSCard(target).isHit());
            scn.DSPass();
        }
        assertFalse(scn.LSCardActionAvailable(saber, "Fire"));
    }

    @Test
    public void MaceWinduIsImmuneToAttrition() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("mace"));
        assertTrue(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), scn.GetLSCard("mace")));
    }

    @Test
    public void MaceWinduStopsBobaFettFromAddingBattleDestinyDrawsOnlyHere() {
        for (boolean withMace : new boolean[]{true, false}) {
            var scn = GetScenario();
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetDSCard("fett"), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
            scn.MoveCardsToLocation(withMace ? site : scn.GetLSStartingLocation(), scn.GetLSCard("mace"));
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSInitiateBattle(site);
            assertEquals(withMace ? 1 : 2, scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), scn.DS, false, true));
        }
    }

    private VirtualTableScenario versionScenario() {
        return new VirtualTableScenario(new HashMap<>(Map.of("v", "2250_45", "current", "1250_45")), new HashMap<>(Map.of()),
                10, 10, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void MaceWinduIdentityAndVersionInfo() {
        var scn = versionScenario();
        assertLegacyVersion(scn.GetLSCard("v").getBlueprint(), scn.GetLSCard("current").getBlueprint(), "1250_45", "",
                LocalDate.of(2009, 12, 7), LocalDate.of(2012, 7, 21),
                "Mace's game text may not be canceled (except at Senate). During battle, Mace may fire one weapon twice. Boba Fett may not add battle destiny draws here. Immune to attrition.");
    }
}
