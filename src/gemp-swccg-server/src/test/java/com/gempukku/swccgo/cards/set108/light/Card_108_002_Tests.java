package com.gempukku.swccgo.cards.set108.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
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

/** Leia With Blaster Rifle */
public class Card_108_002_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "108_2"); // Leia With Blaster Rifle
                    put("falcon", "1_143"); // Millennium Falcon
                    put("han", "1_11"); // Han Solo
                    put("chewie", "2_3"); // Chewbacca
                    put("tibrin", "6_87"); // Tibrin
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
                    put("wampa", "3_93"); // Wampa
                    put("cave", "3_150"); // Hoth: Wampa Cave (7th Marker)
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
    public void LeiaWithBlasterRifleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Leia With Blaster Rifle", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.ENHANCED_PREMIERE, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PREMIUM);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.PERMANENT_WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.FEMALE);
        }});
        assertTrue(card.hasPersona(Persona.LEIA));
        assertEquals(Species.ALDERAANIAN, card.getSpecies());
    }

    @Test
    public void LeiaWithBlasterRifleAddsOneToPowerOfStarshipShePilots() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var falcon = scn.GetLSCard("falcon");
        var tibrin = scn.GetLSCard("tibrin");

        scn.StartGame();
        scn.MoveLocationToTable(tibrin);
        scn.MoveCardsToLocation(tibrin, falcon);
        scn.BoardAsPilot(falcon, card);
        assertEquals(3 + 1, scn.GetPower(falcon));
    }

    @Test
    public void LeiaWithBlasterRifleAddsOneBattleDestinyWithHan() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var han = scn.GetLSCard("han");
        var trooper = scn.GetDSCard("trooper");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, card, han, trooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsSite);
        assertEquals(1 + 1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void LeiaWithBlasterRifleAddsNoBattleDestinyWithoutHan() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var chewie = scn.GetLSCard("chewie");
        var trooper = scn.GetDSCard("trooper");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, card, chewie, trooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsSite);
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void LeiaWithBlasterRifleBlasterRifleHitsForFreeWhenDestinyPlusOneExceedsDefenseValue() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, card, vader);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsSite);
        scn.PrepareLSDestiny(6);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(card, "Fire");
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        assertTrue(vader.isHit());
        assertEquals(0, scn.GetForfeit(vader));
    }

    @Test
    public void LeiaWithBlasterRifleBlasterRifleMissesWhenDestinyPlusOneOnlyEqualsDefenseValue() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, card, vader);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsSite);
        scn.PrepareLSDestiny(5);
        scn.LSUseCardAction(card, "Fire");
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(vader.isHit());
    }

    @Test
    public void LeiaWithBlasterRifleBlasterRifleMayTargetCreature() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var wampa = scn.GetDSCard("wampa");
        var cave = scn.GetDSCard("cave");

        scn.StartGame();
        scn.MoveLocationToTable(cave);
        scn.MoveCardsToLocation(cave, card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToLocation(cave, wampa);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSUseCardAction(cave, "attack");
        scn.PassAllResponses();
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(card, "Fire");
        scn.LSChooseCard(wampa);
        scn.PassAllResponses();
        assertTrue(wampa.isHit());
    }
}
