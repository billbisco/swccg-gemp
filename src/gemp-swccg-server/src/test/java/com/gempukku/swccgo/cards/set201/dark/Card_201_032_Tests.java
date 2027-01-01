package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/** Ng'ok War Beast */
public class Card_201_032_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("rifle", "1_153"); // Blaster Rifle
                    put("proficiency", "5_35"); // Blaster Proficiency
                }},
                new HashMap<>() {{
                    put("card", "201_32"); // Ng'ok War Beast
                    put("trooper", "1_194"); // Stormtrooper
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void NgokWarBeastStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Ng'ok War Beast", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEJARIK);
        }});
    }
    /** Light Side has made a just 'hit' Stormtrooper lost during the weapons segment. */
    private VirtualTableScenario GetLost(boolean warBeast) {
        var scn = GetScenario();
        scn.StartGame();
        if (warBeast) scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("rifle"));
        scn.MoveCardsToLSHand(scn.GetLSCard("proficiency"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.EnsureLSForcePile(2);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(scn.GetLSCard("rifle"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("trooper"));
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("proficiency"), "lost")); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPlayCard(scn.GetLSCard("proficiency"), "lost");
        scn.LSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void NgokWarBeastKeepsCharacterLostBeforeDamageSegmentOnTableUntilItIsForfeited() {
        var scn = GetLost(true);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        scn.SkipToDamageSegment(false);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        scn.LSPayBattleDamageFromReserveDeck();
        scn.DSChooseCard(scn.GetDSCard("trooper")); // still 'hit', so it must be forfeited
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("trooper"));
    }

    @Test
    public void NgokWarBeastCharacterIsLostAtOnceWithoutThisEffect() {
        var scn = GetLost(false);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("trooper"));
    }
}
