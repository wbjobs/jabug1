/*
 * Copyright 2006-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.ldap.core;

import javax.naming.ldap.LdapName;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link LdapEntryIdentification}.
 */
public class LdapEntryIdentificationTests {

	@Test
	public void equalInstancesAreEqualAndShareHashCode() throws Exception {
		LdapEntryIdentification one = new LdapEntryIdentification(new LdapName("cn=john,dc=example,dc=com"),
				new LdapName("cn=john"));
		LdapEntryIdentification two = new LdapEntryIdentification(new LdapName("cn=john,dc=example,dc=com"),
				new LdapName("cn=john"));

		assertThat(one).isEqualTo(two);
		assertThat(two).isEqualTo(one);
		assertThat(one.hashCode()).isEqualTo(two.hashCode());
	}

	@Test
	public void deprecatedConstructorIsEquivalentToLdapNameConstructor() throws Exception {
		LdapEntryIdentification viaLdapName = new LdapEntryIdentification(new LdapName("cn=john,dc=example,dc=com"),
				new LdapName("cn=john"));
		// DistinguishedName folds the attribute keys to lower case by default; the
		// resulting LdapName must still be equal because LdapName comparison is
		// case-insensitive on the attribute type.
		LdapEntryIdentification viaDistinguishedName = new LdapEntryIdentification(
				new DistinguishedName("CN=john,DC=example,DC=com"), new DistinguishedName("CN=john"));

		assertThat(viaDistinguishedName).isEqualTo(viaLdapName);
		assertThat(viaDistinguishedName.hashCode()).isEqualTo(viaLdapName.hashCode());
	}

	@Test
	public void equalsDistinguishesAbsoluteFromRelative() throws Exception {
		LdapName absolute = new LdapName("cn=alice,dc=example,dc=com");
		LdapName relative = new LdapName("cn=bob,dc=example,dc=com");
		LdapEntryIdentification identification = new LdapEntryIdentification(absolute, relative);
		LdapEntryIdentification swapped = new LdapEntryIdentification(relative, absolute);

		assertThat(identification).isNotEqualTo(swapped);
	}

	@Test
	public void hashCodeIsSensitiveToRoleOrder() throws Exception {
		LdapName absolute = new LdapName("cn=alice,dc=example,dc=com");
		LdapName relative = new LdapName("cn=bob,dc=example,dc=com");
		LdapEntryIdentification identification = new LdapEntryIdentification(absolute, relative);
		LdapEntryIdentification swapped = new LdapEntryIdentification(relative, absolute);

		assertThat(identification.hashCode()).isNotEqualTo(swapped.hashCode());
	}

	@Test
	public void differentDnsAreNotEqual() throws Exception {
		LdapEntryIdentification one = new LdapEntryIdentification(new LdapName("cn=john,dc=example,dc=com"),
				new LdapName("cn=john"));
		LdapEntryIdentification other = new LdapEntryIdentification(new LdapName("cn=jane,dc=example,dc=com"),
				new LdapName("cn=jane"));

		assertThat(one).isNotEqualTo(other);
	}

	@Test
	public void notEqualToNullOrDifferentType() throws Exception {
		LdapEntryIdentification identification = new LdapEntryIdentification(new LdapName("cn=john,dc=example,dc=com"),
				new LdapName("cn=john"));

		assertThat(identification.equals(null)).isFalse();
		assertThat(identification.equals("cn=john")).isFalse();
	}

}
