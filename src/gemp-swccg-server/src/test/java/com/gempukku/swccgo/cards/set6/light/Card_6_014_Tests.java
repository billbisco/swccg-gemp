package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Garon Nas Tal */
public class Card_6_014_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "6_14"); // Garon Nas Tal
                    put("saurin", "2_20"); // Saurin
                    put("training", "1_64"); // Sai'torr Kal Fas
                    put("luke", "1_19"); // Luke Skywalker
                    put("training2", "1_64"); // Sai'torr Kal Fas
                }},
                new HashMap<>() {{
                    put("chamber", "6_162"); // Jabba's Palace: Audience Chamber
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void GaronNasTalStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Garon Nas Tal", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.WARRIOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(Species.SAURIN, card.getSpecies());
    }

    /** Garon is at the Audience Chamber or not; these characters are at Marketplace, and those trained carry Sai'torr Kal Fas. */
    private VirtualTableScenario GetGaronScenario(boolean atChamber, boolean trained) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("saurin"), scn.GetLSCard("luke"));
        if (trained) {
            scn.AttachCardsTo(scn.GetLSCard("saurin"), scn.GetLSCard("training"));
            scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("training2"));
        }
        scn.MoveCardsToLocation(atChamber ? scn.GetDSCard("chamber") : site, scn.GetLSCard("card"));
        return scn;
    }

    private int GetForfeitChange(String character, boolean trained) {
        var away = GetGaronScenario(false, trained);
        var there = GetGaronScenario(true, trained);
        return there.GetForfeit(there.GetLSCard(character)) - away.GetForfeit(away.GetLSCard(character));
    }

    private int GetPowerChange(String character, boolean trained) {
        var away = GetGaronScenario(false, trained);
        var there = GetGaronScenario(true, trained);
        return there.GetPower(there.GetLSCard(character)) - away.GetPower(away.GetLSCard(character));
    }

    @Test
    public void GaronNasTalYourOtherSaurinsAreForfeitPlusTwoWhileHeIsAtAudienceChamber() {
        assertEquals(2, GetForfeitChange("saurin", false));
        assertEquals(0, GetForfeitChange("luke", false));
        assertEquals(0, GetForfeitChange("card", false));
    }

    @Test
    public void GaronNasTalYourTrainedCharactersArePowerAndForfeitPlusOne() {
        assertEquals(1, GetForfeitChange("luke", true));
        assertEquals(1, GetPowerChange("luke", true));
        assertEquals(0, GetPowerChange("saurin", false));
    }

    @Test
    public void GaronNasTalBothForfeitBonusesApplyToATrainedSaurin() {
        assertEquals(2 + 1, GetForfeitChange("saurin", true));
    }
}
