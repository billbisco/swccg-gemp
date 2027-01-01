package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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
import static org.junit.Assert.assertTrue;

public class Card_9_136_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("luke", "1_19");
					put("leia", "1_17");
				}},
				new HashMap<>() {{
					put("lightning", "9_136");
					put("emperor", "9_109");
					put("vader", "1_168");
					put("fett", "5_91");
				}},
				20,
				20,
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
	public void ForceLightningStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetDSCard("lightning").getBlueprint();
		assertEquals("Force Lightning", card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.DARK, card.getSide());
		assertEquals(5, card.getDestiny(), scn.epsilon);
		assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.INTERRUPT);
		}});
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.INTERRUPT);
			add(Icon.DEATH_STAR_II);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>());
		assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
		assertEquals(Rarity.R, card.getRarity());
	}

	private VirtualTableScenario Start(boolean captive) {
		var scn = GetScenario();
		var site = scn.GetDSStartingLocation();
		scn.StartGame();
		scn.MoveCardsToLocation(site, scn.GetDSCard("emperor"), scn.GetDSCard("fett"), scn.GetLSCard("luke"));
		scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
		if (captive) scn.CaptureCardWith(scn.GetDSCard("fett"), scn.GetLSCard("luke"));
		scn.MoveCardsToDSHand(scn.GetDSCard("lightning"));
		scn.SkipToDSTurn(Phase.CONTROL);
		return scn;
	}

	@Test
	public void ForceLightningUsedReducesDefenseValueByFourForRemainderOfTurn() {
		var scn = Start(false);
		var luke = scn.GetLSCard("luke");
		assertEquals(4, scn.GetDefense(luke));
		scn.DSPlayUsedInterrupt(scn.GetDSCard("lightning"));
		//test1: only a character present with the Emperor
		assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("leia"))); //test1
		assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("fett"))); //test1
		scn.DSChooseCard(luke);
		scn.PassAllResponses();
		assertEquals(0, scn.GetDefense(luke));
		assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("lightning"));
		scn.SkipToLSTurn();
		assertEquals(4, scn.GetDefense(luke));
	}

	private boolean Kills(boolean captive, int destiny) {
		var scn = Start(captive);
		var luke = scn.GetLSCard("luke");
		var emperor = scn.GetDSCard("emperor");
		int defense = scn.GetDefense(emperor);
		assertTrue(scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), emperor) > 0);
		scn.DSPlayLostInterrupt(scn.GetDSCard("lightning"));
		scn.DSChooseCard(emperor);
		scn.DSChooseCard(luke);
		scn.PrepareDSDestiny(destiny);
		scn.PassAllResponses();
		assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("lightning"));
		//whatever the destiny, the Emperor pays
		assertEquals(defense - 2, scn.GetDefense(emperor));
		assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), emperor), scn.epsilon);
		scn.SkipToLSTurn();
		assertEquals(defense, scn.GetDefense(emperor));
		assertTrue(scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), emperor) > 0);
		return luke.getZone() == Zone.LOST_PILE || luke.getZone() == Zone.TOP_OF_LOST_PILE;
	}

	@Test
	public void ForceLightningLostMakesTargetLostWhenDestinyPlusOneIsMoreThanDefenseValue() {
		//defense value 4
		assertTrue(Kills(false, 4));
		assertFalse(Kills(false, 3));
	}

	@Test
	public void ForceLightningMayTargetCaptive() {
		assertTrue(Kills(true, 7));
	}

	@Test
	public void ForceLightningNeedsEmperorPresent() {
		var scn = GetScenario();
		scn.StartGame();
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
		scn.MoveCardsToDSHand(scn.GetDSCard("lightning"));
		scn.SkipToDSTurn(Phase.CONTROL);
		assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("lightning")));
	}
}
