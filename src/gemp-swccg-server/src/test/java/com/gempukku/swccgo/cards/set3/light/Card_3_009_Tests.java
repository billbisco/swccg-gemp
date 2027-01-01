package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("fx7", "3_9");
                    put("trooper", "1_28");
                    put("han", "1_11");
                    put("tank", "3_32");
                    put("wolfman", "1_30");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("rifle", "1_312");
                    put("stormtrooper", "1_194");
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
    public void FX7StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("fx7").getBlueprint();

        assertEquals("FX-7 (Effex-Seven)", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private boolean LSOffered(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(card);
    }

    private void hitAndForfeitTrooper(VirtualTableScenario scn, String droid, boolean hit) {
        var trooper = scn.GetLSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var rifle = scn.GetDSCard("rifle");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, trooper, vader, scn.GetLSCard(droid));
        scn.AttachCardsTo(vader, rifle);
        scn.DSActivateForceCheat(3);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, site);
        if (hit) {
            scn.PrepareDSDestiny(7);
            scn.DSUseCardAction(rifle, "Fire");
            scn.DSChooseCard(trooper);
            scn.PassAllResponses();
            assertTrue(trooper.isHit());
        }
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(trooper);
    }

    @Test
    public void FX7MayPlaceForfeitedHitCharacterInUsedPile() {
        var scn = GetScenario();
        var fx7 = scn.GetLSCard("fx7");
        var trooper = scn.GetLSCard("trooper");

        hitAndForfeitTrooper(scn, "fx7", true);
        scn.LSUseCardAction(fx7);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, trooper);
    }

    @Test
    public void FX7DoesNothingForForfeitedCharacterThatWasNotHit() {
        var scn = GetScenario();
        var fx7 = scn.GetLSCard("fx7");
        var trooper = scn.GetLSCard("trooper");

        hitAndForfeitTrooper(scn, "fx7", false);
        assertFalse(LSOffered(scn, fx7));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, trooper);
    }
}
