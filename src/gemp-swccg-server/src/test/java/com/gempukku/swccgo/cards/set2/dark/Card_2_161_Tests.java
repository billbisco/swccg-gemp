package com.gempukku.swccgo.cards.set2.dark;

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

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_2_161_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corvette", "1_140");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("laser", "2_161");
                    put("deathStar", "2_143");
                    put("tie", "1_304");
                    put("orbited", "1_289");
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
    public void SuperlaserStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("laser").getBlueprint();

        assertEquals("Superlaser", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.DEATH_STAR, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void SuperlaserDeploysOnlyOnDeathStarAtParsecZero() {
        for (int parsec : new int[]{0, 1}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("deathStar"));
            scn.GetDSCard("deathStar").setParsec(parsec);
            scn.MoveCardsToDSHand(scn.GetDSCard("laser"));
            scn.EnsureDSForcePile(6);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(parsec == 0, scn.DSDeployAvailable(scn.GetDSCard("laser")));
            if (parsec == 0) {
                scn.DSDeployCard(scn.GetDSCard("laser"));
                scn.DSChooseCard(scn.GetDSCard("deathStar"));
                scn.PassAllResponses();
                assertTrue(scn.IsAttachedTo(scn.GetDSCard("deathStar"), scn.GetDSCard("laser")));
            }
        }
    }

    /** The Death Star battles a Corellian Corvette (armor 4) and an X-wing at the given place. */
    private VirtualTableScenario Fire(boolean orbiting, int first, int second) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("deathStar"));
        scn.MoveLocationToTable(scn.GetDSCard("orbited"));
        if (orbiting)
            scn.GetDSCard("deathStar").setSystemOrbited("Tatooine");
        scn.AttachCardsTo(scn.GetDSCard("deathStar"), scn.GetDSCard("laser"));
        var place = orbiting ? scn.GetDSCard("orbited") : scn.GetDSCard("deathStar");
        scn.MoveCardsToLocation(place, scn.GetDSCard("tie"), scn.GetLSCard("corvette"), scn.GetLSCard("xwing"));
        scn.EnsureDSForcePile(6);
        scn.DSStartBattleAndSkipToWeaponsSegment(place);
        scn.PrepareDSDestiny(second);
        scn.PrepareDSDestiny(first);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("laser"));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("xwing")));
        scn.DSChooseCard(scn.GetLSCard("corvette"));
        scn.PassAllResponses();
        assertEquals(force - 4, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void SuperlaserHitsCapitalStarshipWhenTotalDestinyIsGreaterThanDefenseValue() {
        for (boolean orbiting : new boolean[]{false, true}) {
            var hit = Fire(orbiting, 3, 2);
            assertTrue(hit.GetLSCard("corvette").isHit());
            var missed = Fire(orbiting, 3, 1);
            assertFalse(missed.GetLSCard("corvette").isHit());
        }
    }
}
