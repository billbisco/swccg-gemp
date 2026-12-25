package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Mara Jade With Lightsaber (Legacy Block 4, 1240_10 / 601_90): the Virtual Block 4 sheet text, the latest version. */
public class Card_601_090_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("mara", "601_90");
                    put("emperor", "9_109");
                }},
                20,
                20,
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
    public void MaraJadeWithLightsaberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("mara").getBlueprint();
        
        assertEquals("Mara Jade With Lightsaber", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WARRIOR);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.PREMIUM);
            add(Icon.ALIEN);
            add(Icon.IMPERIAL);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.SPY);
        }});
    }

    @Test
    public void MaraJadeWithLightsaberHasTheLatestText() {
        var card = GetScenario().GetDSCard("mara").getBlueprint();
        assertEquals("While Luke or Emperor on table, power +1 and she moves for free. Permanent weapon is •Mara Jade's Lightsaber (may target a character or creature for free; draw two destiny; target hit, and its forfeit = 0, if total destiny > defense value).", card.getGameText());
        assertNull(card.getLegacyVersion());
        assertTrue(card.hasPersona(Persona.MARA_JADE));
    }

    private int ForceUsedToMove(VirtualTableScenario scn) {
        var mara = scn.GetDSCard("mara");
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), mara);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(mara, scn.GetLSCard("cantina"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("cantina"), mara);
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void MaraJadeWithLightsaberIsPowerPlus1AndMovesForFreeWhileLukeOrEmperorOnTable() {
        //test1: neither on table: power 4, moving uses 1 Force
        //test2: Luke on table: power 5, free
        //test3: Emperor on table: power 5, free
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(1, ForceUsedToMove(scn)); //test1
        assertEquals(4, scn.GetPower(scn.GetDSCard("mara"))); //test1

        scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        assertEquals(0, ForceUsedToMove(scn)); //test2
        assertEquals(5, scn.GetPower(scn.GetDSCard("mara"))); //test2

        scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("emperor"));
        assertEquals(0, ForceUsedToMove(scn)); //test3
        assertEquals(5, scn.GetPower(scn.GetDSCard("mara"))); //test3
    }

    private VirtualTableScenario SwingAtHan(int firstDestiny, int secondDestiny) {
        var scn = GetScenario();
        var mara = scn.GetDSCard("mara");
        var han = scn.GetLSCard("han");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, mara, han);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(secondDestiny);
        scn.PrepareDSDestiny(firstDestiny);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(mara);
        scn.DSChooseCard(han);
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void MaraJadeWithLightsaberHitsForFreeWithForfeit0WhenTwoDestinyExceedDefenseValue() {
        //test1: total destiny 4 against defense value 3: hit, forfeit 0
        //test2: total destiny 3: not hit
        var scn = SwingAtHan(1, 3);
        assertEquals(3, scn.GetDefense(scn.GetLSCard("han")));
        assertTrue(scn.GetLSCard("han").isHit()); //test1
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("han"))); //test1

        scn = SwingAtHan(1, 2);
        assertFalse(scn.GetLSCard("han").isHit()); //test2
        assertEquals(6, scn.GetForfeit(scn.GetLSCard("han"))); //test2
    }
}
