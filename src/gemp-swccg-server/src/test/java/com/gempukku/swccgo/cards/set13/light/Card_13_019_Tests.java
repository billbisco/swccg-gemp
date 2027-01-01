package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Ewok Celebration */
public class Card_13_019_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "13_19"); // Ewok Celebration
                    put("wicket", "8_32"); // Wicket
                    put("chirpa", "8_3"); // Chief Chirpa
                    put("spear", "8_12"); // Ewok Spearman
                    put("leia", "1_17"); // Leia Organa
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("forest", "8_161"); // Endor: Dark Forest
                    put("bunker", "8_160"); // Endor: Bunker
                    put("motti", "1_164"); // Admiral Motti
                    put("vader", "1_168"); // Darth Vader
                    put("alter", "1_234"); // Alter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EwokCelebrationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ewok Celebration", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetEndorScenario(boolean withEffect) {
        var scn = GetScenario();
        scn.StartGame();
        if (withEffect)
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("forest"));
        scn.MoveLocationToTable(scn.GetDSCard("bunker"));
        return scn;
    }

    private void AssertBonus(VirtualTableScenario scn, int bonus, String character, int forfeit, int defense) {
        var card = character.equals("motti") ? scn.GetDSCard("motti") : scn.GetLSCard(character);
        assertEquals(forfeit + bonus, scn.GetForfeit(card));
        assertEquals(defense + bonus, scn.GetDefense(card));
    }

    @Test
    public void EwokCelebrationDeploysOnTableForFree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("card"));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void EwokCelebrationAddsOneToForfeitAndDefenseValueOfYourCharactersWithYourEwokAtEndorSite() {
        var scn = GetEndorScenario(true);
        scn.MoveCardsToLocation(scn.GetDSCard("forest"), scn.GetLSCard("wicket"), scn.GetLSCard("leia"), scn.GetDSCard("motti"));
        scn.MoveCardsToLocation(scn.GetDSCard("bunker"), scn.GetLSCard("luke"));
        AssertBonus(scn, 1, "leia", 6, 3);
        AssertBonus(scn, 0, "motti", 5, 3);
        AssertBonus(scn, 0, "luke", 7, 4);
    }

    @Test
    public void EwokCelebrationAddsThreeInsteadWithTwoOfYourEwoksAtThatSite() {
        var scn = GetEndorScenario(true);
        scn.MoveCardsToLocation(scn.GetDSCard("forest"), scn.GetLSCard("wicket"), scn.GetLSCard("chirpa"), scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(scn.GetDSCard("bunker"), scn.GetLSCard("spear"), scn.GetLSCard("luke"));
        AssertBonus(scn, 3, "leia", 6, 3);
        AssertBonus(scn, 1, "luke", 7, 4);
    }

    @Test
    public void EwokCelebrationAddsNothingAtSiteThatIsNotOnEndor() {
        var scn = GetEndorScenario(true);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("wicket"), scn.GetLSCard("leia"));
        AssertBonus(scn, 0, "leia", 6, 3);
    }

    private int GetBattleDestinies(boolean withEffect, boolean onEndor, String... characters) {
        var scn = GetEndorScenario(withEffect);
        var site = onEndor ? scn.GetDSCard("forest") : scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        for (String name : characters)
            scn.MoveCardsToLocation(site, scn.GetLSCard(name));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void EwokCelebrationAddsOneBattleDestinyWhenAllYourAbilityIsProvidedByEwoksAtEndorSite() {
        assertEquals(1, GetBattleDestinies(false, true, "wicket", "chirpa"));
        assertEquals(2, GetBattleDestinies(true, true, "wicket", "chirpa"));
        assertEquals(1, GetBattleDestinies(true, true, "wicket", "luke"));
        assertEquals(1, GetBattleDestinies(true, false, "wicket", "chirpa"));
    }

    @Test
    public void EwokCelebrationIsImmuneToAlter() {
        var scn = GetEndorScenario(true);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
    }
}
