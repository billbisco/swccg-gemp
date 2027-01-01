package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_6_176o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("speeder", "3_069"); //maneuver 4
                }},
                new HashMap<>()
                {{
                    put("cannon", "6_176o"); //Double Laser Cannon
                    put("barge", "6_172"); //Jabba's Sail Barge
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private boolean speederHitWithDestiny(int destiny) {
        var scn = GetScenario();

        var speeder = scn.GetLSCard("speeder");
        var cannon = scn.GetDSCard("cannon");
        var barge = scn.GetDSCard("barge");
        var warrior = scn.GetDSFiller(1);
        var site = scn.GetDSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLocation(site, barge, speeder);
        scn.BoardAsPassenger(barge, warrior);
        scn.AttachCardsTo(barge, cannon);
        scn.EnsureDSForcePile(6);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassBattleStartResponses();
        int force = scn.GetDSForcePileCount();

        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(cannon, "Fire");
        scn.DSChooseCard(warrior);
        scn.DSChooseCard(speeder);
        scn.PassAllResponses();

        assertEquals(4, scn.GetDefense(speeder));
        assertEquals(force - 2, scn.GetDSForcePileCount());
        return speeder.isHit();
    }

    @Test
    public void DoubleLaserCannonPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("cannon").getBlueprint();

        assertEquals("Double Laser Cannon", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.VEHICLE, card.getCardSubtype());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LASER_CANNON);
        }});
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    @Test
    public void DoubleLaserCannonPrintedHitsWhenDestinyPlusTwoIsMoreThanDefenseValue() {
        assertTrue(speederHitWithDestiny(3));
    }

    @Test
    public void DoubleLaserCannonPrintedMissesWhenDestinyPlusTwoEqualsDefenseValue() {
        assertFalse(speederHitWithDestiny(2));
    }
}
