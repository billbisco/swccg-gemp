package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_078_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shutdown", "1_78");
                    put("artoo", "6_3");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("blaster", "1_317");
                    put("trooper2", "1_194");
                    put("blaster2", "1_317");
                }},
                40, 40,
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
    public void DroidShutdownStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("shutdown").getBlueprint();

        assertEquals("Droid Shutdown", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
    }

    private void fireAt(VirtualTableScenario scn, PhysicalCardImpl target) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("artoo"), scn.GetLSCard("han"), scn.GetDSCard("trooper"), scn.GetDSCard("trooper2"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"));
        scn.AttachCardsTo(scn.GetDSCard("trooper2"), scn.GetDSCard("blaster2"));
        scn.MoveCardsToLSHand(scn.GetLSCard("shutdown"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
        scn.DSChooseCard(target);
        scn.PassForceUseResponses();
    }


    @Test
    public void DroidShutdownCancelsTargetingOfYourDroidAndProtectsItForTheTurn() {
        var scn = GetScenario();
        var shutdown = scn.GetLSCard("shutdown");
        var artoo = scn.GetLSCard("artoo");
        var han = scn.GetLSCard("han");
        var blaster2 = scn.GetDSCard("blaster2");
        fireAt(scn, artoo);
        scn.LSPlayCard(shutdown, "Cancel targeting");
        scn.LSChooseCard(artoo);
        scn.PassAllResponses();
        assertFalse(artoo.isHit());
        assertInZone(Zone.USED_PILE, shutdown);
        scn.LSPass();
        scn.DSUseCardAction(blaster2, "Fire");
        assertTrue(scn.DSHasCardChoiceAvailable(han));
        assertFalse(scn.DSHasCardChoiceAvailable(artoo));
    }

    @Test
    public void DroidShutdownCannotSaveACharacterWhoIsNotADroid() {
        var scn = GetScenario();
        var shutdown = scn.GetLSCard("shutdown");
        var han = scn.GetLSCard("han");
        fireAt(scn, han);
        scn.PassAllResponses();
        assertTrue(han.isHit());
        assertInHand(shutdown);
    }
}
