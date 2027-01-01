package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

/** Ninth Sister */
public class Card_213_011_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                    put("chewie", "2_3"); // Chewbacca
                    put("leia", "1_17"); // Leia Organa
                    put("luke", "1_19"); // Luke Skywalker
                    put("blaster", "1_152"); // Blaster
                }},
                new HashMap<>() {{
                    put("card", "213_11"); // Ninth Sister
                    put("trooper", "1_194"); // Stormtrooper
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
    public void NinthSisterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Ninth Sister", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.VIRTUAL_SET_13);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.INQUISITOR);
            add(Keyword.FEMALE);
        }});
        assertEquals(Species.DOWUTIN, card.getSpecies());
    }

    @Test
    public void NinthSisterLosesTwoDefenseValueWhileOpponentHasWeaponPresent() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var han = scn.GetLSCard("han");
        var blaster = scn.GetLSCard("blaster");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, han);
        int defense = scn.GetDefense(card);
        scn.AttachCardsTo(han, blaster);
        assertEquals(defense - 2, scn.GetDefense(card));
    }

    @Test
    public void NinthSisterResetsOpponentsTotalBattleDestinyToZero() {
        var scn = GetScenario();


        assertEquals(0, TotalLightBattleDestiny(scn, "leia"));
    }

    @Test
    public void NinthSisterDoesNotResetBattleDestinyWithOpponentsCharacterOfAbilityAboveThreeHere() {
        var scn = GetScenario();


        assertEquals(4, TotalLightBattleDestiny(scn, "luke"));
    }

    private int TotalLightBattleDestiny(VirtualTableScenario scn, String companion) {
        var dsSite = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, scn.GetDSCard("card"), scn.GetDSCard("trooper"), scn.GetLSCard("chewie"), scn.GetLSCard(companion));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PrepareLSDestiny(4);
        scn.SkipToDamageSegment(true);
        assertEquals(1, scn.gameState().getBattleState().getNumBattleDestinyDrawn(VirtualTableScenario.LS));
        return scn.GetLSTotalDestiny();
    }
}
