package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_13_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shield", "13_6");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("fett", "13_59");
                    put("greedo", "2_89");
                    put("abyssin", "6_91");
                    put("myo", "1_189");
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
    public void AnotherPatheticLifeformStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("shield").getBlueprint();

        assertEquals("Another Pathetic Lifeform", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Battle destiny draws of Boba Fett (adds two), Greedo and the other alien. */
    private int DarkSideDraws(String alien, boolean shieldOnTable) {
        var scn = GetScenario();
        var shield = scn.GetLSCard("shield");
        var luke = scn.GetLSCard("luke");
        var fett = scn.GetDSCard("fett");
        var greedo = scn.GetDSCard("greedo");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        if (shieldOnTable) scn.MoveCardsToLSSideOfTable(shield);
        scn.MoveCardsToLocation(site, luke, fett, greedo, scn.GetDSCard(alien));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        for (int i = 0; i < 3; ++i) scn.PrepareDSDestiny(1);
        scn.SkipToPowerSegment();
        scn.DSChooseYes();
        scn.PassAllResponsesUntil("battle destiny?");
        // each draw is a 1
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void AnotherPatheticLifeformLimitsOpponentToTwoBattleDestinyWithNonUniqueAlien() {
        assertEquals(3, DarkSideDraws("abyssin", false));
        assertEquals(2, DarkSideDraws("abyssin", true));
    }

    @Test
    public void AnotherPatheticLifeformDoesNotLimitOpponentWithUniqueAliensOnly() {
        assertEquals(3, DarkSideDraws("myo", true));
    }
}
