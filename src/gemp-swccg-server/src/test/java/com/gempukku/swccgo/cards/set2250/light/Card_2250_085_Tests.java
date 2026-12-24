package com.gempukku.swccgo.cards.set2250.light;

import com.gempukku.swccgo.common.CardSubtype;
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

/** Elegant Lightsaber original version of 1250_85. */
public class Card_2250_085_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("elegant", "2250_85");
                    put("mace", "2250_45");
                    put("jedi", "1_21"); // Obi-Wan
                    put("luke", "1_19");
                    put("trooperls", "1_28");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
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
    public void ElegantLightsaberStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("elegant").getBlueprint();

        assertEquals("Elegant Lightsaber", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.LEGACY_BLOCK_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
    }

    @Test
    public void ElegantLightsaberDeploysOnAJediOnly() {
        var scn = GetScenario();
        var elegant = scn.GetLSCard("elegant");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("jedi"), scn.GetLSCard("mace"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(elegant);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(elegant);
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        scn.LSChooseCard(scn.GetLSCard("jedi"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("jedi"), elegant));
    }

    private VirtualTableScenario DrainAt(boolean opponentsSite) {
        var scn = GetScenario();
        scn.StartGame();
        var site = opponentsSite ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("jedi"));
        scn.AttachCardsTo(scn.GetLSCard("jedi"), scn.GetLSCard("elegant"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        return scn;
    }

    @Test
    public void ElegantLightsaberMayAddOneToForceDrainAtOpponentsSite() {
        var scn = DrainAt(true);
        for (int i = 0; i < 6 && scn.GetDecidingPlayer().equals(scn.DS); i++)
            scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("elegant"), "Add 1 to Force drain");
        scn.PassAllResponses();
        assertEquals(2, scn.GetForceDrainTotal());
    }

    @Test
    public void ElegantLightsaberNeedNotAddToTheForceDrain() {
        var scn = DrainAt(true);
        scn.PassAllResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }

    @Test
    public void ElegantLightsaberDoesNotAddToForceDrainAtYourOwnSite() {
        var scn = DrainAt(false);
        assertTrue(scn.IsActiveForceDrain());
        for (int i = 0; i < 6 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            assertFalse(scn.GetDecidingPlayer().equals(scn.LS) && scn.LSCardActionAvailable(scn.GetLSCard("elegant")));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }

    /** The Jedi fires at Vader (defense value 6) for free, drawing the two given destinies. */
    private VirtualTableScenario Fire(int first, int second) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("jedi"), scn.GetDSCard("vader"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetLSCard("jedi"), scn.GetLSCard("elegant"));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(second);
        scn.PrepareLSDestiny(first);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("elegant"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void ElegantLightsaberHitsAndTargetMayNotSatisfyAttritionIfTwoDestinyExceedDefenseValue() {
        var scn = Fire(5, 2);
        assertTrue(scn.GetDSCard("vader").isHit());
        assertTrue(scn.game().getModifiersQuerying().cannotSatisfyAttrition(scn.gameState(), scn.GetDSCard("vader")));
        assertFalse(scn.game().getModifiersQuerying().cannotSatisfyAttrition(scn.gameState(), scn.GetDSCard("trooper")));
    }

    @Test
    public void ElegantLightsaberMissesIfTwoDestinyEqualDefenseValue() {
        var scn = Fire(4, 2);
        assertFalse(scn.GetDSCard("vader").isHit());
        assertFalse(scn.game().getModifiersQuerying().cannotSatisfyAttrition(scn.gameState(), scn.GetDSCard("vader")));
    }

    private VirtualTableScenario versionScenario() {
        return new VirtualTableScenario(new HashMap<>(Map.of("v", "2250_85", "current", "1250_85")), new HashMap<>(Map.of()),
                10, 10, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ElegantLightsaberIdentityAndVersionInfo() {
        var scn = versionScenario();
        assertLegacyVersion(scn.GetLSCard("v").getBlueprint(), scn.GetLSCard("current").getBlueprint(), "1250_85", "",
                LocalDate.of(2009, 12, 7), LocalDate.of(2012, 7, 21),
                "Deploy on a Jedi. May add 1 to Force drain at opponent's site where present. May target a character or creature for free. Draw two destiny. Target hit, and may not be used to satisfy attrition If total destiny > defense value.");
    }
}
