package com.gempukku.swccgo.cards.set1220.dark;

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
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;
import com.gempukku.swccgo.logic.modifiers.querying.Cards;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1220_046_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "108_2");
                    put("lukeSaber", "9_90");
                }},
                new HashMap<>() {{
                    put("impact", "1220_46");
                    put("trooper", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                Shields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void SuddenImpactStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("impact").getBlueprint();

        assertEquals("Sudden Impact", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    static final StartingSetup Shields = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("s1", "13_52");
                put("s2", "13_54");
                put("s3", "13_61");
                put("s4", "13_63");
                put("s5", "13_51");
                put("s6", "13_81");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.DSExpectDecision("to stack");
            assertEquals(5, scn.DSGetChoiceMin());
            assertEquals(5, scn.DSGetChoiceMax());
            scn.DSChooseCards(scn.GetDSCard("s1"), scn.GetDSCard("s2"), scn.GetDSCard("s3"), scn.GetDSCard("s4"), scn.GetDSCard("s5"));
        }
    };

    @Test
    public void SuddenImpactStacksExactlyFiveCardsFromOutsideDeckFaceDown() {
        var scn = GetScenario();
        scn.StartGame();
        var impact = scn.GetDSCard("impact");
        assertInZone(Zone.SIDE_OF_TABLE, impact);
        assertEquals(5, scn.GetStackedCards(impact).size());
        assertInZone(Zone.STACKED_FACE_DOWN, scn.GetDSCard("s1"));
        assertInZone(Zone.OUTSIDE_OF_DECK, scn.GetDSCard("s6"));
    }

    @Test
    public void SuddenImpactPlaysThreeDefensiveShieldsPerGame() {
        var scn = GetScenario();
        scn.StartGame();
        var impact = scn.GetDSCard("impact");
        scn.SkipToPhase(Phase.DEPLOY);
        for (String shield : new String[]{"s1", "s2", "s3"}) {
            scn.DSUseCardAction(impact, "Play a Defensive Shield");
            scn.DSChooseCard(scn.GetDSCard(shield));
            scn.PassAllResponses();
            assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard(shield));
            scn.LSPass();
        }
        assertFalse(scn.DSCardActionAvailable(impact));
        assertEquals(2, scn.GetStackedCards(impact).size());
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(impact));
    }

    private void HitVader(boolean permanentWeapon, int forfeit) {
        var scn = GetScenario();
        scn.StartGame();
        var vader = scn.GetDSCard("trooper");
        var site = scn.GetLSStartingLocation();
        var shooter = scn.GetLSCard(permanentWeapon ? "leia" : "luke");
        scn.MoveCardsToLocation(site, vader, shooter);
        if (!permanentWeapon)
            scn.AttachCardsTo(shooter, scn.GetLSCard("lukeSaber"));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(7);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(permanentWeapon ? shooter : scn.GetLSCard("lukeSaber"), "Fire");
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertTrue(vader.isHit());
        assertEquals(forfeit, scn.GetForfeit(vader));
    }

    @Test
    public void SuddenImpactMakesCharacterHitByPermanentWeaponPrintedForfeitMinusThree() {
        HitVader(true, 5);
    }

    @Test
    public void SuddenImpactDoesNotProtectFromLightsaberCard() {
        HitVader(false, 0);
    }

    @Test
    public void SuddenImpactOnTableSetsPermanentWeaponForfeitFlag() {
        var scn = GetScenario();
        var impact = scn.GetDSCard("impact");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(impact);
        assertInZone(Zone.SIDE_OF_TABLE, impact);
        assertTrue(scn.game().getModifiersQuerying().hasFlagActive(
                scn.gameState(), ModifierFlag.PERMANENT_WEAPONS_MAY_NOT_RESET_FORFEIT_TO_ZERO));
    }
}
