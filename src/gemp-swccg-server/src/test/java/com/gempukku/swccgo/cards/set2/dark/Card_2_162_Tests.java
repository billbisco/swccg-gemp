package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_2_162_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("target", "1_19");
					put("creature", "7_52");
				}},
				new HashMap<>() {{
					put("rifle", "2_162");
					put("named", "2_108");
					put("named2", "1_165");
					put("other", "1_194");
					put("droid", "4_101");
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
	public void URoRRuRRRsHuntingRifleStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetDSCard("rifle").getBlueprint();
		assertEquals("URoRRuR'R'R's Hunting Rifle", card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.DARK, card.getSide());
		assertEquals(5, card.getDestiny(), scn.epsilon);
		assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.WEAPON);
		}});
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.WEAPON);
			add(Icon.A_NEW_HOPE);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
			add(Keyword.RIFLE);
		}});
		assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
		assertEquals(Rarity.U1, card.getRarity());
	}

	private int DeployCost(String character) {
		var scn = GetScenario();
		scn.StartGame();
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(character), scn.GetDSCard("droid"));
		scn.MoveCardsToDSHand(scn.GetDSCard("rifle"));
		scn.SkipToDSTurn();
		scn.DSActivateForceCheat(4);
		scn.SkipToPhase(Phase.DEPLOY);
		int force = scn.GetDSForcePileCount();
		scn.DSDeployCard(scn.GetDSCard("rifle"));
		assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("droid")));
		scn.DSChooseCard(scn.GetDSCard(character));
		scn.PassAllResponses();
		assertTrue(scn.IsAttachedTo(scn.GetDSCard(character), scn.GetDSCard("rifle")));
		return force - scn.GetDSForcePileCount();
	}

	@Test
	public void URoRRuRRRsHuntingRifleDeploysForOneForceOnNamedCharactersAndThreeOnOthers() {
		assertEquals(1, DeployCost("named"));
		assertEquals(1, DeployCost("named2"));
		assertEquals(3, DeployCost("other"));
	}

	private boolean HitsCharacter(int destiny) {
		//the target has ability 4 and so defense value 4
		var scn = GetScenario();
		var site = scn.GetDSStartingLocation();
		var target = scn.GetLSCard("target");
		scn.StartGame();
		scn.MoveCardsToLocation(site, scn.GetDSCard("other"), target);
		scn.AttachCardsTo(scn.GetDSCard("other"), scn.GetDSCard("rifle"));
		scn.SkipToDSTurn();
		scn.DSActivateForceCheat(4);
		scn.SkipToPhase(Phase.BATTLE);
		scn.DSInitiateBattle(site);
		scn.PassAllResponses();
		assertTrue(scn.AwaitingDSWeaponsSegmentActions());
		assertEquals(4, scn.GetDefense(target));
		int force = scn.GetDSForcePileCount();
		scn.DSUseCardAction(scn.GetDSCard("rifle"));
		if (scn.DSHasCardChoiceAvailable(target)) scn.DSChooseCard(target);
		scn.PrepareDSDestiny(destiny);
		scn.PassAllResponses();
		assertEquals(force - 1, scn.GetDSForcePileCount());
		return target.isHit();
	}

	@Test
	public void URoRRuRRRsHuntingRifleSubtractsOneAgainstCharacter() {
		//6 - 1 = 5 is more than 4; 5 - 1 = 4 is not
		assertTrue(HitsCharacter(6));
		assertFalse(HitsCharacter(5));
	}

	private boolean HitsCreature(int destiny) {
		var scn = GetScenario();
		var creature = scn.GetLSCard("creature");
		scn.StartGame();
		scn.SkipToDSTurn(Phase.CONTROL);
		scn.DSActivateForceCheat(4);
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("other"), creature);
		scn.AttachCardsTo(scn.GetDSCard("other"), scn.GetDSCard("rifle"));
		scn.SkipToPhase(Phase.BATTLE);
		scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate attack");
		scn.PassAllResponses();
		assertEquals(2, scn.GetDefense(creature));
		scn.DSUseCardAction(scn.GetDSCard("rifle"));
		if (scn.DSHasCardChoiceAvailable(creature)) scn.DSChooseCard(creature);
		scn.PrepareDSDestiny(destiny);
		scn.PassAllResponses();
		return creature.isHit() || creature.getZone() == Zone.TOP_OF_LOST_PILE;
	}

	@Test
	public void URoRRuRRRsHuntingRifleAddsTwoAgainstCreature() {
		assertTrue(HitsCreature(1));
		assertFalse(HitsCreature(0));
	}
}
