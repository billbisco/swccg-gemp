package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Tatooine: Krayt Dragon Pass */
public class Card_7_294_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                }},
                new HashMap<>() {{
                    put("card", "7_294"); // Tatooine: Krayt Dragon Pass
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
                    put("bones", "2_122"); // Krayt Dragon Bones
                    put("eisley", "1_295"); // Tatooine: Mos Eisley
                    put("trooper2", "1_194"); // Stormtrooper
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TatooineKraytDragonPassStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Tatooine: Krayt Dragon Pass", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
    }

    /** Total battle destiny each player gets from a drawn 3 in a battle here, with Dark Side at the other Tatooine sites given. */
    private VirtualTableScenario BattleHere(boolean marketplace, boolean eisley) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("tarkin"), scn.GetDSCard("trooper"), scn.GetLSCard("obiwan"));
        if (marketplace)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        if (eisley)
            scn.MoveCardsToLocation(scn.GetDSCard("eisley"), scn.GetDSCard("trooper2"));
        scn.EnsureDSForcePile(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSCard("card"));
        scn.PassAllResponses();
        scn.PrepareDSDestiny(3);
        scn.PrepareLSDestiny(3);
        scn.SkipToDamageSegment(true);
        return scn;
    }

    @Test
    public void TatooineKraytDragonPassDarkSideAddsOneToEachBattleDestinyDrawForEachTatooineBattlegroundSiteItOccupies() {
        assertEquals(3 + 1, BattleHere(false, false).GetDSTotalDestiny());
        assertEquals(3 + 2, BattleHere(true, false).GetDSTotalDestiny());
        assertEquals(3 + 3, BattleHere(true, true).GetDSTotalDestiny());
        assertEquals(3, BattleHere(true, true).GetLSTotalDestiny());
    }

    @Test

    public void TatooineKraytDragonPassLightSideForceDrainMinusOneHereWhileKraytDragonBonesOnTable() {

        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("obiwan"));
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("card"), scn.LS), scn.epsilon);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("bones"));
        assertEquals(1 - 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("card"), scn.LS), scn.epsilon);
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("card"), scn.DS), scn.epsilon);
    }
}
