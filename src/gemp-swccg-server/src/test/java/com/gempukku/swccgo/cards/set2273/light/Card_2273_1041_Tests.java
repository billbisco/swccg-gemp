package com.gempukku.swccgo.cards.set2273.light;

import com.gempukku.swccgo.cards.set1281.dark.Vb81RestTestSupport;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.set2271.VersionAsserts.assertLocationVersion;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Original Coruscant (V) (first printing 2011-06-03), a version of 1273_41: same text as PC-E1, no Dark Force icon. */
public class Card_2273_1041_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("coruscant", "2273_1041");
                }},
                new HashMap<>() {{
                    put("dscoruscant", "12_165");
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
    public void CoruscantSpecialEditionCoruscantVStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("coruscant").getBlueprint();

        assertEquals(Title.Coruscant, card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(0, card.getParsec());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);

            add(Icon.LEGACY_BLOCK_7);
            add(Icon.SPECIAL_EDITION);
        }});
        assertEquals(2, card.getIconCount(Icon.LIGHT_FORCE));
        assertEquals(0, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_7_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void CoruscantSpecialEditionCoruscantVDarkSideForceGenerationPlusOneIfYourCoruscantWasConverted() {
        var scn = GetScenario();
        var coruscant = scn.GetLSCard("coruscant");
        var dscoruscant = scn.GetDSCard("dscoruscant");

        scn.StartGame();
        scn.MoveCardsToDSHand(dscoruscant);
        scn.MoveCardsToLSHand(coruscant);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployLocation(dscoruscant);
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.DEPLOY);
        float before = scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), dscoruscant, scn.DS);
        scn.LSDeployLocation(coruscant);
        scn.PassAllResponses();
        assertEquals(Zone.LOCATIONS, coruscant.getZone());
        assertEquals(Zone.CONVERTED_LOCATIONS, dscoruscant.getZone());
        // The first printing has no Dark Side icon; +1 because the Dark Side Coruscant system was converted
        assertEquals(1, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), coruscant, scn.DS), scn.epsilon);
        assertTrue(before >= 1);
    }

    @Test
    public void CoruscantSpecialEditionCoruscantVIfJustConvertedMayRaiseThisSystemToTheTop() {
        var scn = GetScenario();
        var coruscant = scn.GetLSCard("coruscant");
        var dscoruscant = scn.GetDSCard("dscoruscant");

        scn.StartGame();
        scn.MoveCardsToDSHand(dscoruscant);
        scn.MoveCardsToLSHand(coruscant);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployLocation(coruscant);
        scn.PassAllResponses();
        assertEquals(Zone.LOCATIONS, coruscant.getZone());

        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployLocation(dscoruscant);
        Vb81RestTestSupport.passUntil(scn, () -> scn.LSActionAvailable("Raise Coruscant (V) to the top"));
        assertEquals(Zone.CONVERTED_LOCATIONS, coruscant.getZone());
        assertTrue(scn.LSActionAvailable("Raise Coruscant (V) to the top"));
        scn.LSChooseAction("Raise Coruscant (V) to the top");
        scn.PassAllResponses();
        assertEquals(Zone.LOCATIONS, coruscant.getZone());
        assertEquals(Zone.CONVERTED_LOCATIONS, dscoruscant.getZone());
    }


    @Test
    public void CoruscantSpecialEditionOriginalCoruscantIsTheCurrentCardWithItsOwnText() {
        var version = VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint("2273_1041");
        var current = VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint("1273_41");
        assertLocationVersion(version, current, "1273_41", "", LocalDate.of(2011, 6, 3), LocalDate.of(2011, 6, 22),
                "If just converted, may raise this system to the top.",
                "If your Coruscant system was converted, Force generation +1 here.", true);
    }

    @Test
    public void CoruscantSpecialEditionOriginalCoruscantHasNoDarkForceIcon() {
        var version = VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint("2273_1041");
        var current = VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint("1273_41");
        assertEquals(0, version.getIconCount(com.gempukku.swccgo.common.Icon.DARK_FORCE));
        assertEquals(1, current.getIconCount(com.gempukku.swccgo.common.Icon.DARK_FORCE));
        assertEquals(current.getIconCount(com.gempukku.swccgo.common.Icon.LIGHT_FORCE), version.getIconCount(com.gempukku.swccgo.common.Icon.LIGHT_FORCE));
        assertEquals(current.getIconCount(com.gempukku.swccgo.common.Icon.PLANET), version.getIconCount(com.gempukku.swccgo.common.Icon.PLANET));
    }

    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(new java.util.HashMap<>() {{
            put("version", "2273_1041");
            put("current", "1273_41");
        }}, new java.util.HashMap<>() {{
        }}, 30, 30, com.gempukku.swccgo.framework.StartingSetup.DefaultLSGroundLocation,
                com.gempukku.swccgo.framework.StartingSetup.DefaultDSGroundLocation, com.gempukku.swccgo.framework.StartingSetup.NoLSStartingInterrupts,
                com.gempukku.swccgo.framework.StartingSetup.NoDSStartingInterrupts, com.gempukku.swccgo.framework.StartingSetup.NoLSShields,
                com.gempukku.swccgo.framework.StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CoruscantSpecialEditionOriginalCoruscantIsTheSameUniqueCardAsTheCurrentCard() {
        com.gempukku.swccgo.cards.set2271.VersionAsserts.assertSameUniqueCard(this::scenario, false, "version", "current", (s, c) -> {
            if (c != null) s.MoveLocationToTable(c);
        });
    }



}
