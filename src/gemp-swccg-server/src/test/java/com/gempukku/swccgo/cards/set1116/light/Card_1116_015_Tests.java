package com.gempukku.swccgo.cards.set1116.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1116_015_Tests {
    private static final String ROAR = "Deploy Grrrghrrrgh! from Reserve Deck";
    private static final String SITE = "Deploy a site to Kashyyyk from Reserve Deck";

    private VirtualTableScenario GetScenario(boolean starting) {
        var light = new HashMap<>(Map.of("forest", "1116_16", "haven", "1116_17", "roar", "1116_14", "farm", "1_132", "tantive", "2_73", "biggs", "1_3"));
        if (!starting) light.put("kashyyyk", "1116_15");
        return new VirtualTableScenario(light,
                new HashMap<>(Map.of("destroyer", "1_301", "pilot1", "1_180", "pilot2", "1_180", "darkKashyyyk", "2_146")),
                20, 20, starting ? StartingSetup.LSStartingLocation("1116_15") : StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void KashyyykStatsIconsAndGameTextAreCorrect() {
        var scn = GetScenario(true);
        var card = scn.GetLSStartingLocation().getBlueprint();
        assertEquals(Title.Kashyyyk, card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getParsec());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals("Total ability of 6 or more required for you to draw battle destiny here.", card.getLocationDarkSideGameText());
        assertEquals(2, card.getIconCount(Icon.LIGHT_FORCE));
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.LOCATION)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.LIGHT_FORCE, Icon.DARK_FORCE, Icon.PLANET, Icon.A_NEW_HOPE, Icon.EPISODE_I)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Searchable() {
        var scn = GetScenario(true);
        scn.StartGame();
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("forest"), scn.GetLSCard("haven"), scn.GetLSCard("roar"), scn.GetLSCard("farm"));
        return scn;
    }

    private void Deploy(VirtualTableScenario scn, String text, PhysicalCardImpl card) {
        scn.LSUseCardAction(scn.GetLSStartingLocation(), text);
        scn.PassAllResponses();
        if (scn.LSHasCardChoiceAvailable(card)) scn.LSChooseCard(card);
        if (scn.LSDecisionAvailable("On which side")) scn.LSChoose("Left");
        scn.PassAllResponses();
        if (scn.AwaitingDSDeployPhaseActions()) scn.DSPass();
    }

    @Test
    public void KashyyykAsStartingLocationDeploysGrrrghrrrghAndASiteEachOncePerTurn() {
        var scn = Searchable();
        var kashyyyk = scn.GetLSStartingLocation();
        Deploy(scn, ROAR, scn.GetLSCard("roar"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("roar"));
        assertFalse(scn.LSCardActionAvailable(kashyyyk, ROAR));
        assertTrue(scn.LSCardActionAvailable(kashyyyk, SITE));
        Deploy(scn, SITE, scn.GetLSCard("forest"));
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("forest"));
        assertFalse(scn.LSCardActionAvailable(kashyyyk, SITE));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardActionAvailable(kashyyyk, SITE));
    }

    @Test
    public void KashyyykDoesNotDeployASiteOfAnotherPlanet() {
        var scn = Searchable();
        scn.LSUseCardAction(scn.GetLSStartingLocation(), SITE);
        scn.PassAllResponses();
        var ids = scn.LSGetADParamAsList("blueprintId");
        var selectable = scn.LSGetADParamAsList("selectable");
        assertEquals("true", selectable.get(ids.indexOf(scn.GetLSCard("forest").getBlueprintId(true))));
        assertEquals("true", selectable.get(ids.indexOf(scn.GetLSCard("haven").getBlueprintId(true))));
        assertEquals("false", selectable.get(ids.indexOf(scn.GetLSCard("farm").getBlueprintId(true))));
    }

    @Test
    public void KashyyykThatWasNotYourStartingLocationDeploysNothing() {
        var scn = GetScenario(false);
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(kashyyyk));
    }

    @Test
    public void KashyyykMayNotBeConverted() {
        var scn = GetScenario(true);
        scn.StartGame();
        var dark = scn.GetDSCard("darkKashyyyk");
        scn.MoveCardsToDSHand(dark);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(dark));
    }

    /** Dark battles at Kashyyyk with the Devastator (permanent pilot ability 2) and the given characters aboard; true if Dark may draw battle destiny. */
    private boolean DarkMayDrawBattleDestiny(int ability, String... aboard) {
        var scn = GetScenario(true);
        scn.StartGame();
        var kashyyyk = scn.GetLSStartingLocation();
        var destroyer = scn.GetDSCard("destroyer");
        scn.MoveCardsToLocation(kashyyyk, destroyer, scn.GetLSCard("tantive"));
        scn.BoardAsPilot(scn.GetLSCard("tantive"), scn.GetLSCard("biggs"));
        for (String key : aboard) scn.BoardAsPilot(destroyer, scn.GetDSCard(key));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(1);
        scn.DSInitiateBattle(kashyyyk);
        scn.SkipToPowerSegment();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        assertEquals(ability, scn.GetDSAbilityAtLocation(kashyyyk));
        return scn.DSDecisionAvailable("battle destiny?");
    }

    @Test
    public void KashyyykDarkSideNeedsSixAbilityToDrawBattleDestiny() {
        assertFalse(DarkMayDrawBattleDestiny(4, "pilot1"));
        assertTrue(DarkMayDrawBattleDestiny(6, "pilot1", "pilot2"));
    }

    @Test
    public void KashyyykDarkSideTextDoesNotRestrictLightSide() {
        var scn = GetScenario(true);
        scn.StartGame();
        var kashyyyk = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard("destroyer"), scn.GetLSCard("tantive"));
        scn.BoardAsPilot(scn.GetLSCard("tantive"), scn.GetLSCard("biggs"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(1);
        scn.LSInitiateBattle(kashyyyk);
        scn.SkipToPowerSegment();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        assertEquals(4, scn.GetLSAbilityAtLocation(kashyyyk));
        assertTrue(scn.LSDecisionAvailable("battle destiny?"));
    }
}
