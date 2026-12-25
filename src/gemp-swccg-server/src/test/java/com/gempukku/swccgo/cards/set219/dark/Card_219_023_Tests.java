package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Tusken Raider With Hunting Rifle */
public class Card_219_023_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("creature", "7_52"); // Scurrier
                }},
                new HashMap<>() {{
                    put("card", "219_23"); // Tusken Raider With Hunting Rifle
                    put("jundland", "1_293"); // Tatooine: Jundland Wastes
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TuskenRaiderWithHuntingRifleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Tusken Raider With Hunting Rifle", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.TUSKEN_RAIDER, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    /** The Hunting Rifle has been fired at Luke (defense value 4) at the given site, drawing the given destiny. */
    private VirtualTableScenario GetFired(boolean atJundlandWastes, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("jundland"));
        var site = atJundlandWastes ? scn.GetDSCard("jundland") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void TuskenRaiderWithHuntingRifleHitsAndReducesForfeitByTwoWhenDestinyPlusOneExceedsDefenseValue() {
        var scn = GetFired(false, 4);
        assertTrue(scn.GetLSCard("luke").isHit());
        assertEquals(5, scn.GetForfeit(scn.GetLSCard("luke")));
    }

    @Test
    public void TuskenRaiderWithHuntingRifleMissesWhenDestinyPlusOneEqualsDefenseValue() {
        var scn = GetFired(false, 3);
        assertFalse(scn.GetLSCard("luke").isHit());
    }

    @Test
    public void TuskenRaiderWithHuntingRifleAddsOneToWeaponDestinyFiringFromJundlandWastes() {
        var scn = GetFired(true, 3);
        assertTrue(scn.GetLSCard("luke").isHit());
    }

    @Test
    public void TuskenRaiderWithHuntingRifleHitsCreatureInAttack() {
        var scn = GetScenario();
        scn.StartGame();
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("creature"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate attack");
        scn.PassAllResponses();
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("creature"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("creature").isHit());
    }
}
