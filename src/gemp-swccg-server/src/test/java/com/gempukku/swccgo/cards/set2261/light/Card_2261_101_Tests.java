package com.gempukku.swccgo.cards.set2261.light;

import com.gempukku.swccgo.cards.set1261.light.SoloDefenseTestSupport;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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
import java.util.List;
import java.util.Map;

import static com.gempukku.swccgo.cards.LegacyVersionAssertions.assertLegacyVersion;
import static org.junit.Assert.assertEquals;
import static com.gempukku.swccgo.cards.LegacyVersionAssertions.assertLegacyVersion;
import static org.junit.Assert.assertTrue;

/** Original Solo Han (V) (Virtual Block 6.1 sheet), a version of 1261_101: the shared solo-defense tests run on it. */
public class Card_2261_101_Tests extends SoloDefenseTestSupport {
    public Card_2261_101_Tests() { super("2261_101", "1_11", "13_21", "5_79"); }

    @Test public void SoloHanCurrentTextIsThePCCardListText() {
        // Master List (2013, PC-E3) is the latest text (Bill 2026-11-11).
        var text = fixture().GetLSCard("interrupt").getBlueprint().getGameText();
        assertEquals("Use 1 Force to ▼ (or retrieve) non-[Reflections III] Han. OR If a battle just initiated, and Han defending alone at a site, his forfeit cannot be reduced, he adds one destiny to power (+1 for each character and vehicle present), and draws one battle destiny if not able to otherwise. (Immune to Sense.)", text);
        assertTrue(text.contains("Reflections III"));
    }

    @Test public void SoloHanExactFinalLegacyInterrupt() {
        var scn = fixture(); var b = scn.GetLSCard("interrupt").getBlueprint();
        assertEquals("Solo Han", b.getTitle()); assertEquals(4, b.getDestiny(), scn.epsilon);
        assertEquals(Uniqueness.UNIQUE, b.getUniqueness()); assertTrue(b.hasVirtualSuffix());
        assertEquals(Side.LIGHT, b.getSide()); assertEquals(Rarity.V, b.getRarity());
        assertEquals(CardSubtype.LOST, b.getCardSubtype()); assertEquals(ExpansionSet.VIRTUAL_BLOCK_6_1, b.getExpansionSet());
        scn.BlueprintCardTypeCheck(b, new ArrayList<>(List.of(CardType.INTERRUPT)));
        scn.BlueprintIconCheck(b, new ArrayList<>(List.of(Icon.INTERRUPT, Icon.LEGACY_BLOCK_6)));
        scn.BlueprintKeywordCheck(b, new ArrayList<>());
    }

    @Test public void SoloHanCannotRetrieveTheReflectionsThreeFalconWithHanAboard() {
        var scn = fixture(); var card = scn.GetLSCard("interrupt"); var excluded = scn.GetLSCard("inverse");
        scn.MoveCardsToLSHand(card); scn.MoveCardsToTopOfLSLostPile(excluded);
        scn.SkipToLSTurn(Phase.CONTROL); scn.EnsureLSForcePile(3);
        scn.LSPlayCard(card, "Retrieve from Lost Pile"); scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(excluded));
    }

    @Test public void SoloHanCannotRetrieveAPermanentWeaponHan() {
        // "non-[Permanent Weapon] Han": Han With Heavy Blaster Pistol is excluded.
        var scn = new com.gempukku.swccgo.framework.VirtualTableScenario(new java.util.HashMap<>(java.util.Map.of("interrupt", "2261_101", "hwhbp", "108_1")),
                new java.util.HashMap<>(), 40, 40, com.gempukku.swccgo.framework.StartingSetup.LSStartingLocation("5_79"),
                com.gempukku.swccgo.framework.StartingSetup.DefaultDSGroundLocation, com.gempukku.swccgo.framework.StartingSetup.NoLSStartingInterrupts,
                com.gempukku.swccgo.framework.StartingSetup.NoDSStartingInterrupts, com.gempukku.swccgo.framework.StartingSetup.NoLSShields,
                com.gempukku.swccgo.framework.StartingSetup.NoDSShields, "legacy");
        scn.StartGame();
        var card = scn.GetLSCard("interrupt"); var excluded = scn.GetLSCard("hwhbp");
        scn.MoveCardsToLSHand(card); scn.MoveCardsToTopOfLSLostPile(excluded);
        scn.SkipToLSTurn(Phase.CONTROL); scn.EnsureLSForcePile(3);
        scn.LSPlayCard(card, "Retrieve from Lost Pile"); scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(excluded));
    }
    // The Master List (2013, current) and PC card image put the "(+1 for each character and vehicle present)" on the
    // added destiny: the shared SoloDefenseTestSupport tests run as written. The card-list overrides are on 2261_1101.


    @Test
    public void SoloHanIdentityAndVersionInfo() {
        var scn = new VirtualTableScenario(new HashMap<>(Map.of("v", "2261_101", "current", "1261_101")), new HashMap<>(),
                10, 10, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
        assertLegacyVersion(scn.GetLSCard("v").getBlueprint(), scn.GetLSCard("current").getBlueprint(), "1261_101", "",
                LocalDate.of(2009, 9, 4), LocalDate.of(2012, 7, 21),
                "Use 1 Force to ▼ (or retrieve) non-[Reflections III] Han. OR If a battle just initiated, and Han defending alone at a site, his forfeit cannot be reduced, he adds one destiny to power (+1 for each character and vehicle present), and draws one battle destiny if not able to otherwise. (Immune to Sense.)");
    }
}
