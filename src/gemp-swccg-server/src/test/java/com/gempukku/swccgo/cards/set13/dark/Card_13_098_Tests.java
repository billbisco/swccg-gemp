package com.gempukku.swccgo.cards.set13.dark;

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

/** Wipe Them Out, All Of Them */
public class Card_13_098_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lando", "13_27"); // Lando Calrissian, Scoundrel
                    put("leia", "108_2"); // Leia With Blaster Rifle
                    put("han", "1_11"); // Han Solo
                    put("alien", "6_24"); // Klatooinian Revolutionary
                    put("xwing", "1_146"); // X-wing
                    put("falcon", "1_143"); // Millennium Falcon
                    put("unique", "1_20"); // Momaw Nadon
                    put("frigate", "9_80"); // Nebulon-B Frigate
                }},
                new HashMap<>() {{
                    put("card", "13_98"); // Wipe Them Out, All Of Them
                    put("vader", "1_168"); // Darth Vader
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("tatooine", "1_289"); // Tatooine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WipeThemOutAllOfThemStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Wipe Them Out, All Of Them", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Han, Leia With Blaster Rifle and Lando add up to three battle destiny; the given card is in the battle with them. */
    private int GetBattleDestinyWith(String other, boolean atSystem) {
        var scn = GetScenario();
        var location = atSystem ? scn.GetDSCard("tatooine") : scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        if (atSystem) {
            scn.MoveCardsToLocation(location, scn.GetLSCard("falcon"), scn.GetDSCard("destroyer"));
            scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"), scn.GetLSCard("lando"));
            scn.BoardAsPassenger(scn.GetLSCard("falcon"), scn.GetLSCard("leia"));
        }
        else
            scn.MoveCardsToLocation(location, scn.GetLSCard("han"), scn.GetLSCard("lando"), scn.GetLSCard("leia"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(location, scn.GetLSCard(other));
        scn.EnsureLSForcePile(2);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(location);
        scn.PassAllResponses();
        return Math.min(scn.GetLSBattleDestinyCount(), scn.GetLSBattleDestinyLimit());
    }

    @Test
    public void WipeThemOutAllOfThemLimitsOpponentToTwoBattleDestinyWhileNonUniqueAlienOrStarfighterInBattle() {
        //test1: non-unique alien; test2: unique alien; test3: non-unique starfighter; test4: non-unique capital starship
        assertEquals(2, GetBattleDestinyWith("alien", false)); //test1
        assertEquals(3, GetBattleDestinyWith("unique", false)); //test2
        assertEquals(2, GetBattleDestinyWith("xwing", true)); //test3
        assertEquals(3, GetBattleDestinyWith("frigate", true)); //test4
    }
}
