package com.gempukku.swccgo.cards.set1112.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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
import static org.junit.Assert.assertTrue;

public class Card_1112_038_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "1_17"); // defense value 3
                    put("docking", "1_129");
                    put("cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("mara", "1112_38");
                    put("emperor", "9_109");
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
    public void MaraJadeWithLightsaberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("mara").getBlueprint();

        assertEquals("Mara Jade With Lightsaber", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals("Spy. Ordered to kill Luke Skywalker. Assumed the identity of a dancer named 'Arica' in order to sneak into Jabba's palace.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.MARA_JADE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE); add(Keyword.SPY);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.IMPERIAL);
            add(Icon.PREMIUM);
            add(Icon.WARRIOR);
            add(Icon.PERMANENT_WEAPON);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_12, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void MaraJadeWithLightsaberIsPowerPlusOneOnlyWhileLukeOrEmperorOnTable() {
        var scn = GetScenario();
        var mara = scn.GetDSCard("mara");
        var luke = scn.GetLSCard("luke");
        var emperor = scn.GetDSCard("emperor");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), mara);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));

        //test1: neither on table
        //test2: opponent's Luke at another site
        //test3: Emperor alone
        //test4: both do not add twice
        assertEquals(4, scn.GetPower(mara)); //test1
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        assertEquals(5, scn.GetPower(mara)); //test2
        scn.MoveCardsToLSHand(luke);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), emperor);
        assertEquals(5, scn.GetPower(mara)); //test3
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        assertEquals(5, scn.GetPower(mara)); //test4
    }

    private int forceUsedToMove(boolean lukeOnTable) {
        var scn = GetScenario();
        var mara = scn.GetDSCard("mara");
        var cantina = scn.GetLSCard("cantina");
        var docking = scn.GetLSCard("docking");

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveLocationToTable(docking);
        scn.MoveCardsToLocation(cantina, mara);
        if (lukeOnTable)
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToDSTurn(Phase.MOVE);
        scn.EnsureDSForcePile(2);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(mara, docking);
        scn.PassAllResponses();
        assertAtLocation(docking, mara);
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void MaraJadeWithLightsaberMovesForFreeWhileLukeOnTable() {
        assertEquals(0, forceUsedToMove(true));
    }

    @Test
    public void MaraJadeWithLightsaberPaysToMoveWithoutLukeOrEmperor() {
        assertEquals(1, forceUsedToMove(false));
    }

    /** Mara fires her lightsaber at Leia (defense value 3, forfeit 6), drawing the two given destinies. */
    private VirtualTableScenario fireAtLeia(int firstDestiny, int secondDestiny) {
        var scn = GetScenario();
        var mara = scn.GetDSCard("mara");
        var leia = scn.GetLSCard("leia");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, mara, leia);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(3, scn.GetDefense(leia));
        scn.PrepareDSDestiny(secondDestiny);
        scn.PrepareDSDestiny(firstDestiny);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(mara, "Fire");
        scn.DSChooseCard(leia);
        assertEquals(force, scn.GetDSForcePileCount());
        scn.PassWeaponFireWithDestinyDraw(2);
        return scn;
    }

    @Test
    public void MaraJadeWithLightsaberHitsForFreeAndMakesForfeitZeroIfTotalOfTwoDestinyExceedsDefenseValue() {
        var scn = fireAtLeia(2, 2);
        assertTrue(scn.GetLSCard("leia").isHit());
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("leia")));
    }

    @Test
    public void MaraJadeWithLightsaberMissesIfTotalOfTwoDestinyEqualsDefenseValue() {
        var scn = fireAtLeia(2, 1);
        assertFalse(scn.GetLSCard("leia").isHit());
        assertEquals(6, scn.GetForfeit(scn.GetLSCard("leia")));
    }
}
